package com.example.trouble;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {
    private final JdbcTemplate jdbc;
    private final InterbankTransferService transferService;

    public AccountController(JdbcTemplate jdbc, InterbankTransferService transferService) {
        this.jdbc = jdbc;
        this.transferService = transferService;
    }

    // 잔액 조회. 대외 기관을 호출하지 않고 DB만 읽는다.
    @GetMapping("/api/accounts/{no}")
    public Map<String, Object> balance(@PathVariable String no) {
        Long balance = jdbc.queryForObject("SELECT balance FROM account WHERE account_no = ?", Long.class, no);
        return Map.of("accountNo", no, "balance", balance);
    }

    // 타행 이체. 대외 기관을 호출한다.
    @PostMapping("/api/interbank-transfers")
    public Map<String, Object> transfer(@RequestParam String from, @RequestParam long amount) {
        long start = System.currentTimeMillis();
        long balance = transferService.transfer(from, amount);
        return Map.of("from", from, "balance", balance, "ms", System.currentTimeMillis() - start);
    }

    // 고친 타행 이체. 대외 기관을 호출하는 동안 DB 커넥션을 잡고 있지 않는다.
    @PostMapping("/api/interbank-transfers-fixed")
    public Map<String, Object> transferFixed(@RequestParam String from, @RequestParam long amount) {
        long start = System.currentTimeMillis();
        long balance = transferService.transferFixed(from, amount);
        return Map.of("from", from, "balance", balance, "ms", System.currentTimeMillis() - start);
    }
}
