package com.example.trouble;

import java.sql.PreparedStatement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class InterbankTransferService {
    private final JdbcTemplate jdbc;
    private final RemotePriceClient external;
    private final TransactionTemplate tx;

    public InterbankTransferService(JdbcTemplate jdbc, RemotePriceClient external, TransactionTemplate tx) {
        this.jdbc = jdbc;
        this.external = external;
        this.tx = tx;
    }

    // 트랜잭션 안에서 대외 기관을 호출한다. 응답을 기다리는 동안 DB 커넥션을 계속 붙잡는다.
    @Transactional
    public long transfer(String fromNo, long amount) {
        jdbc.update("UPDATE account SET balance = balance - ? WHERE account_no = ?", amount, fromNo);
        jdbc.update("INSERT INTO interbank_transfer (from_no, amount, status) VALUES (?, ?, 'SENT')", fromNo, amount);
        external.fetch(1, "default"); // 대외 기관에 이체를 요청한다
        return jdbc.queryForObject("SELECT balance FROM account WHERE account_no = ?", Long.class, fromNo);
    }

    // 고친 방법. 출금과 요청 기록을 먼저 커밋하고, 커넥션을 반납한 뒤 대외 기관을 호출한다.
    // 응답을 받으면 짧은 트랜잭션으로 결과를 기록한다.
    public long transferFixed(String fromNo, long amount) {
        Long id = tx.execute(status -> {
            jdbc.update("UPDATE account SET balance = balance - ? WHERE account_no = ?", amount, fromNo);
            KeyHolder key = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO interbank_transfer (from_no, amount, status) VALUES (?, ?, 'REQUESTED')",
                        new String[] {"id"});
                ps.setString(1, fromNo);
                ps.setLong(2, amount);
                return ps;
            }, key);
            return key.getKey().longValue();
        });
        external.fetch(1, "default"); // 커넥션 없이 대외 기관의 응답을 기다린다
        return tx.execute(status -> {
            jdbc.update("UPDATE interbank_transfer SET status = 'SENT' WHERE id = ?", id);
            return jdbc.queryForObject("SELECT balance FROM account WHERE account_no = ?", Long.class, fromNo);
        });
    }
}
