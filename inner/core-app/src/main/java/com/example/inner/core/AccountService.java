package com.example.inner.core;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 원장을 바꾸는 거래. 업무 규칙(계좌 상태, 잔액, 한도) 확인은 모두 여기서 한다. */
@Service
public class AccountService {

    private final JdbcClient db;
    private final BizDay bizDay;
    private final ChannelGuard guard;
    private final InquiryService inquiry;

    public AccountService(JdbcClient db, BizDay bizDay, ChannelGuard guard, InquiryService inquiry) {
        this.db = db;
        this.bizDay = bizDay;
        this.guard = guard;
        this.inquiry = inquiry;
    }

    /** 같은 은행 안의 계좌 이체(TRF01). */
    @Transactional
    public Map<String, Object> transfer(TxHeader h, String fromAcct, String toAcct, long amount, String memo) {
        if (amount <= 0) {
            throw new BizException(ErrorCode.E001, "amount " + amount);
        }
        // 채널계가 10자로 막더라도 계정계는 컬럼 길이(40바이트)를 다시 확인한다. 확인하지 않으면 DB 오류(ORA-12899)가 그대로 난다.
        if (memo != null && memo.getBytes(StandardCharsets.UTF_8).length > 40) {
            throw new BizException(ErrorCode.E001, "memo " + memo.getBytes(StandardCharsets.UTF_8).length + "바이트");
        }
        if (fromAcct.equals(toAcct)) {
            throw new BizException(ErrorCode.E104, fromAcct);
        }
        // 두 계좌를 계좌 번호 순서로 잠근다. 순서를 정해 두지 않으면 맞이체가 서로를 기다리는 교착 상태가 생긴다.
        List<String> order = fromAcct.compareTo(toAcct) < 0 ? List.of(fromAcct, toAcct) : List.of(toAcct, fromAcct);
        Map<String, Map<String, Object>> locked = new LinkedHashMap<>();
        for (String acct : order) {
            Map<String, Object> row = db.sql("SELECT acct_no, status, balance FROM account WHERE acct_no = ? FOR UPDATE")
                    .param(acct).query().listOfRows().stream().findFirst()
                    .orElseThrow(() -> new BizException(ErrorCode.E101, acct));
            locked.put(acct, row);
        }
        for (Map<String, Object> row : locked.values()) {
            if (!"ACTIVE".equals(row.get("STATUS"))) {
                throw new BizException(ErrorCode.E102, row.get("ACCT_NO") + " " + row.get("STATUS"));
            }
        }
        String dt = bizDay.today();
        guard.checkTransfer(h.channel(), fromAcct, amount, dt);
        long fromBal = ((Number) locked.get(fromAcct).get("BALANCE")).longValue();
        if (fromBal < amount) {
            throw new BizException(ErrorCode.E103, "잔액 " + fromBal);
        }
        long toBal = ((Number) locked.get(toAcct).get("BALANCE")).longValue();
        String outTx = post(fromAcct, dt, "TRF_OUT", amount, fromBal - amount, h, memo);
        String inTx = post(toAcct, dt, "TRF_IN", amount, toBal + amount, h, memo);
        inquiry.evict(fromAcct, toAcct);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("bizDt", dt);
        res.put("outTxNo", outTx);
        res.put("inTxNo", inTx);
        res.put("fromBalance", fromBal - amount);
        return res;
    }

    private String post(String acct, String dt, String type, long amount, long after, TxHeader h, String memo) {
        db.sql("UPDATE account SET balance = ?, upd_ts = SYSTIMESTAMP WHERE acct_no = ?").params(after, acct).update();
        long seq = db.sql("SELECT tx_seq.NEXTVAL FROM dual").query(Long.class).single();
        String txNo = dt + String.format("%012d", seq);
        db.sql("""
                INSERT INTO tx_hist (tx_no, acct_no, biz_dt, tx_type, amount, balance_after, channel, guid, memo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(new ArrayList<>(java.util.Arrays.asList(txNo, acct, dt, type, amount, after, h.channel(), h.guid(), memo)))
                .update();
        return txNo;
    }
}
