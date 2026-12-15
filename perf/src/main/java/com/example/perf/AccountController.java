package com.example.perf;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
public class AccountController {
    private final JdbcClient jdbc;

    public AccountController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // 잔액 조회: 계좌 번호로 한 건을 읽는다.
    @GetMapping("/accounts/{accountNo}")
    public Map<String, Object> balance(@PathVariable String accountNo) {
        return jdbc.sql("SELECT account_no, balance FROM account WHERE account_no = ?")
                .param(accountNo)
                .query().singleRow();
    }

    // 거래 내역 조회: 계좌의 최근 이체 20건을 읽는다(5편). transfer_log에는 계좌 번호 인덱스가 없다.
    @GetMapping("/accounts/{accountNo}/transfers")
    public List<Map<String, Object>> history(@PathVariable String accountNo) {
        return jdbc.sql("SELECT transfer_id, from_account, to_account, amount, created_at FROM transfer_log "
                        + "WHERE from_account = ? ORDER BY transfer_id DESC FETCH FIRST 20 ROWS ONLY")
                .param(accountNo)
                .query().listOfRows();
    }

    // 이체: 출금 계좌에서 빼고 입금 계좌에 더한 뒤 거래 내역을 남긴다.
    @PostMapping("/transfers")
    @Transactional
    public Map<String, Object> transfer(@RequestBody TransferRequest req) {
        int debited = jdbc.sql("UPDATE account SET balance = balance - ?, updated_at = SYSTIMESTAMP "
                        + "WHERE account_no = ? AND balance >= ?")
                .params(req.amount(), req.from(), req.amount()).update();
        if (debited != 1) throw new IllegalStateException("잔액 부족 또는 계좌 없음: " + req.from());
        jdbc.sql("UPDATE account SET balance = balance + ?, updated_at = SYSTIMESTAMP WHERE account_no = ?")
                .params(req.amount(), req.to()).update();
        jdbc.sql("INSERT INTO transfer_log (from_account, to_account, amount) VALUES (?, ?, ?)")
                .params(req.from(), req.to(), req.amount()).update();
        return Map.of("result", "OK");
    }

    public record TransferRequest(String from, String to, long amount) {}
}
