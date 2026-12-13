package com.example.bank;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

// 6편 조치: 키를 바꾼 뒤 모든 계좌번호를 현재 키로 다시 암호화하고, 검색용 값도 현재 검색용 키로 다시 만든다.
// --bank.crypto.rewrap=true 로 실행할 때만 동작한다.
@Component
@Order(1) // 테스트 데이터를 넣기 전에 실행한다.
@ConditionalOnProperty(name = "bank.crypto.rewrap", havingValue = "true")
public class KeyRotationRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(KeyRotationRunner.class);
    private final JdbcTemplate jdbc;
    private final AccountCrypto crypto;
    private final TransactionTemplate tx;

    public KeyRotationRunner(JdbcTemplate jdbc, AccountCrypto crypto, TransactionTemplate tx) {
        this.jdbc = jdbc;
        this.crypto = crypto;
        this.tx = tx;
    }

    @Override
    public void run(ApplicationArguments args) {
        Map<String, Integer> before = new TreeMap<>();
        tx.executeWithoutResult(status -> { // 한 건이라도 실패하면 모두 되돌린다.
            List<Map<String, Object>> rows = jdbc.queryForList("SELECT acct_idx, acct_enc FROM account");
            for (Map<String, Object> row : rows) {
                String oldIdx = (String) row.get("ACCT_IDX");
                String oldEnc = (String) row.get("ACCT_ENC");
                before.merge(AccountCrypto.versionOf(oldEnc), 1, Integer::sum);
                String acctNo = crypto.decrypt(oldEnc);
                jdbc.update("UPDATE account SET acct_idx = ?, acct_enc = ? WHERE acct_idx = ?",
                        crypto.index(acctNo), crypto.encrypt(acctNo), oldIdx);
            }
        });
        log.info("키 교체 완료: 교체 전 버전별 건수={}, 현재 버전={}", before, crypto.currentVersion());
    }
}
