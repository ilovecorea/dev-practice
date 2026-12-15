package com.example.deposit.data;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** 계좌 잔액을 읽고 쓴다. 실습에서는 DB 대신 메모리를 쓴다. */
@Repository
public class AccountRepository {

    private static final String BROKEN_ACCOUNT_NO = "9990000000001";

    private final Map<String, Long> balances = new ConcurrentHashMap<>(Map.of(
            "1101234567890", 100_000L,
            BROKEN_ACCOUNT_NO, 100_000L));

    public Optional<Long> findBalance(String accountNo) {
        if (BROKEN_ACCOUNT_NO.equals(accountNo)) {
            // 시스템 오류를 재현하려고 일부러 실패하는 계좌
            throw new IllegalStateException("DB 연결 실패: jdbc:oracle:thin:@10.0.0.5:1521/DEPOSIT");
        }
        return Optional.ofNullable(balances.get(accountNo));
    }

    public void updateBalance(String accountNo, long balance) {
        balances.put(accountNo, balance);
    }
}
