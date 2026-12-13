package com.example.bank;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AccountController {
    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    private final JdbcTemplate jdbc;
    private final AccountCrypto crypto;

    public AccountController(JdbcTemplate jdbc, AccountCrypto crypto) {
        this.jdbc = jdbc;
        this.crypto = crypto;
    }

    // 4편 조치: 조회할 고객을 요청 파라미터로 받지 않고, 로그인할 때 세션에 저장한 ID로 정한다.
    @GetMapping("/accounts")
    public List<Map<String, Object>> accounts(HttpSession session) {
        String loginId = (String) session.getAttribute("loginId");
        // 3편 조치: 값을 SQL 문자열에 붙이지 않고 바인드 변수(?)로 넘긴다.
        // 5편 조치: 암호화해 저장한 계좌번호를 복호화해 돌려준다.
        List<Map<String, Object>> rows = jdbc.query(
                "SELECT acct_enc, product, balance FROM account WHERE login_id = ?",
                (rs, n) -> Map.<String, Object>of(
                        "ACCT_NO", crypto.decrypt(rs.getString("acct_enc")),
                        "PRODUCT", rs.getString("product"),
                        "BALANCE", rs.getBigDecimal("balance")),
                loginId);
        // 7편 조치: 계좌번호는 가려서 남기고, 잔액은 남기지 않는다.
        log.info("계좌 조회 owner={} count={} accounts={}", loginId, rows.size(),
                rows.stream().map(r -> LogSafe.maskAccount((String) r.get("ACCT_NO"))).toList());
        return rows;
    }

    // 5편: 계좌번호로 계좌 하나를 찾는다. 암호문으로는 찾을 수 없으므로 검색용 HMAC 값으로 찾는다.
    @GetMapping("/account")
    public Map<String, Object> account(@RequestParam String no, HttpSession session) {
        String loginId = (String) session.getAttribute("loginId");
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT product, balance FROM account WHERE acct_idx = ? AND login_id = ?",
                crypto.index(no), loginId);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "계좌가 없습니다.");
        }
        return rows.get(0);
    }
}
