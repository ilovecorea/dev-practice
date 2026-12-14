package com.example.trouble;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 8편: DB가 원인인 장애를 재현하는 API. Oracle 프로필(compose.oracle.yaml)에서 실행한다.
@RestController
public class DbIncidentController {
    private final JdbcTemplate jdbc;

    public DbIncidentController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // 출금. 계좌 행을 UPDATE하므로, 다른 세션이 같은 행을 잠그고 있으면 기다린다.
    @PostMapping("/api/db/withdraw")
    @Transactional
    public Map<String, Object> withdraw(@RequestParam String from, @RequestParam long amount) {
        long start = System.currentTimeMillis();
        jdbc.update("UPDATE account SET balance = balance - ? WHERE account_no = ?", amount, from);
        return Map.of("from", from, "ms", System.currentTimeMillis() - start);
    }

    // 고친 출금. 행 잠금을 최대 3초만 기다리고, 그 안에 얻지 못하면 오류로 끝낸다.
    @PostMapping("/api/db/withdraw-wait")
    @Transactional
    public Map<String, Object> withdrawWait(@RequestParam String from, @RequestParam long amount) {
        long start = System.currentTimeMillis();
        jdbc.queryForObject("SELECT balance FROM account WHERE account_no = ? FOR UPDATE WAIT 3", Long.class, from);
        jdbc.update("UPDATE account SET balance = balance - ? WHERE account_no = ?", amount, from);
        return Map.of("from", from, "ms", System.currentTimeMillis() - start);
    }

    // 일자별 거래 합계. 거래일 컬럼을 TO_CHAR로 감싸므로 tx_date 인덱스를 쓰지 못한다.
    @GetMapping("/api/db/daily-total")
    public Map<String, Object> dailyTotal(@RequestParam String date) {
        long start = System.currentTimeMillis();
        Map<String, Object> row = jdbc.queryForMap(
                "SELECT COUNT(*) cnt, SUM(amount) total FROM tx_history WHERE TO_CHAR(tx_date, 'YYYYMMDD') = ?", date);
        return Map.of("date", date, "count", row.get("CNT"), "total", row.get("TOTAL"),
                "ms", System.currentTimeMillis() - start);
    }

    // 고친 SQL. 거래일 컬럼을 그대로 두고 범위로 비교하므로 인덱스를 쓴다.
    @GetMapping("/api/db/daily-total-fixed")
    public Map<String, Object> dailyTotalFixed(@RequestParam String date) {
        long start = System.currentTimeMillis();
        Map<String, Object> row = jdbc.queryForMap(
                "SELECT COUNT(*) cnt, SUM(amount) total FROM tx_history "
                        + "WHERE tx_date >= TO_DATE(?, 'YYYYMMDD') AND tx_date < TO_DATE(?, 'YYYYMMDD') + 1", date, date);
        return Map.of("date", date, "count", row.get("CNT"), "total", row.get("TOTAL"),
                "ms", System.currentTimeMillis() - start);
    }
}
