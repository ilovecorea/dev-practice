package com.example.inner.core;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

/**
 * 조회 거래(5편). 어디서 읽을지 설정으로 정한다.
 * inner.read.source=primary: 원장(core.account)에서 읽는다.
 * inner.read.source=replica: 조회 전용 DB 역할의 구체화된 뷰(replica.account_mv)에서 읽는다.
 * inner.read.cache=true: 잔액 조회 결과를 캐시에 담아 두고 다시 쓴다.
 * 요청 본문에 fresh=true 가 있으면 설정과 상관없이 원장에서 읽는다.
 */
@Service
public class InquiryService {

    private final JdbcClient db;
    private final String source;
    private final boolean cacheOn;
    private final boolean evictOnWrite;
    private final Cache cache;

    public InquiryService(JdbcClient db, CacheManager cacheManager,
                          @Value("${inner.read.source:primary}") String source,
                          @Value("${inner.read.cache:false}") boolean cacheOn,
                          @Value("${inner.read.evict-on-write:true}") boolean evictOnWrite) {
        this.db = db;
        this.source = source;
        this.cacheOn = cacheOn;
        this.evictOnWrite = evictOnWrite;
        this.cache = cacheManager.getCache("balance");
    }

    public Map<String, Object> balance(String acctNo, boolean fresh) {
        if (cacheOn && !fresh) {
            Cache.ValueWrapper hit = cache.get(acctNo);
            if (hit != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> cached = new LinkedHashMap<>((Map<String, Object>) hit.get());
                cached.put("readFrom", "cache");
                return cached;
            }
        }
        boolean replica = "replica".equals(source) && !fresh;
        String table = replica ? "replica.account_mv" : "account";
        Map<String, Object> row = db.sql("SELECT acct_no, cust_name, product_cd, status, balance FROM " + table + " WHERE acct_no = ?")
                .param(acctNo).query().listOfRows().stream().findFirst()
                .orElseThrow(() -> new BizException(ErrorCode.E101, acctNo));
        LocalDateTime asOf = replica
                ? db.sql("SELECT refreshed_ts FROM replica.refresh_log").query(LocalDateTime.class).single()
                : db.sql("SELECT LOCALTIMESTAMP FROM dual").query(LocalDateTime.class).single();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("acctNo", row.get("ACCT_NO"));
        res.put("custName", row.get("CUST_NAME"));
        res.put("productCd", row.get("PRODUCT_CD"));
        res.put("status", row.get("STATUS"));
        res.put("balance", ((Number) row.get("BALANCE")).longValue());
        res.put("asOf", asOf.withNano(0).toString());
        res.put("readFrom", replica ? "replica" : "primary");
        if (cacheOn) {
            cache.put(acctNo, res);
        }
        return res;
    }

    public Map<String, Object> history(String acctNo, long count) {
        boolean replica = "replica".equals(source);
        String table = replica ? "replica.tx_hist_mv" : "tx_hist";
        List<Map<String, Object>> rows = db.sql("SELECT tx_no, biz_dt, tx_type, amount, balance_after, channel FROM " + table
                        + " WHERE acct_no = ? ORDER BY tx_ts DESC, tx_no DESC FETCH FIRST ? ROWS ONLY")
                .params(acctNo, count).query().listOfRows();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("acctNo", acctNo);
        res.put("count", rows.size());
        res.put("items", rows.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("txNo", r.get("TX_NO"));
            m.put("bizDt", r.get("BIZ_DT"));
            m.put("txType", r.get("TX_TYPE"));
            m.put("amount", ((Number) r.get("AMOUNT")).longValue());
            m.put("balanceAfter", ((Number) r.get("BALANCE_AFTER")).longValue());
            m.put("channel", r.get("CHANNEL"));
            return m;
        }).toList());
        res.put("readFrom", replica ? "replica" : "primary");
        return res;
    }

    /** 이체가 끝나면 두 계좌의 캐시를 지운다. inner.read.evict-on-write=false 면 지우지 않는다(5편에서 비교). */
    public void evict(String... acctNos) {
        if (!evictOnWrite) {
            return;
        }
        for (String a : acctNos) {
            cache.evict(a);
        }
    }
}
