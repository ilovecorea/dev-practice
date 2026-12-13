package com.example.bank;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

// 5편: 실습용 가짜 데이터를 비밀번호 해시와 계좌번호 암호문으로 바꿔 넣는다.
// 실제 고객 정보는 테스트에 쓰지 않는다(전자금융감독규정 제13조제1항제8호).
@Component
public class TestDataLoader implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final PasswordHasher hasher;
    private final AccountCrypto crypto;

    public TestDataLoader(JdbcTemplate jdbc, PasswordHasher hasher, AccountCrypto crypto) {
        this.jdbc = jdbc;
        this.hasher = hasher;
        this.crypto = crypto;
    }

    @Override
    public void run(ApplicationArguments args) {
        // 6편: 데이터가 이미 있으면 넣지 않는다.
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM customer", Integer.class);
        if (count != null && count > 0) {
            return;
        }
        customer("kim01", "kim1234!", "김하나", "010-1111-2222");
        customer("lee02", "lee5678!", "이두리", "010-3333-4444");
        account("110-234-567890", "kim01", "보통예금", 1500000);
        account("110-234-567891", "kim01", "정기예금", 10000000);
        account("110-987-654321", "lee02", "보통예금", 320000);
    }

    private void customer(String id, String password, String name, String phone) {
        jdbc.update("INSERT INTO customer (login_id, password, name, phone) VALUES (?, ?, ?, ?)",
                id, hasher.hash(password), name, phone);
    }

    private void account(String acctNo, String owner, String product, long balance) {
        jdbc.update("INSERT INTO account (acct_idx, acct_enc, login_id, product, balance) VALUES (?, ?, ?, ?, ?)",
                crypto.index(acctNo), crypto.encrypt(acctNo), owner, product, balance);
    }
}
