package com.example.bank;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);
    static final int MAX_FAILS = 5; // 비밀번호 입력 오류 허용 횟수
    private final JdbcTemplate jdbc;
    private final PasswordHasher hasher;
    // 없는 ID로 로그인할 때도 해시를 계산해, 응답 시간으로 ID가 있는지 알 수 없게 한다.
    private final String dummyHash;

    public LoginController(JdbcTemplate jdbc, PasswordHasher hasher) {
        this.jdbc = jdbc;
        this.hasher = hasher;
        this.dummyHash = hasher.hash("dummy-password");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String loginId, @RequestParam String password,
                                   HttpServletRequest request) {
        // 4편 조치 1: 오류 횟수를 넘긴 계정은 비밀번호가 맞아도 로그인시키지 않는다.
        List<Integer> fails = jdbc.queryForList(
                "SELECT fail_count FROM customer WHERE login_id = ?", Integer.class, loginId);
        if (!fails.isEmpty() && fails.get(0) >= MAX_FAILS) {
            log.warn("잠긴 계정 로그인 시도 loginId={}", LogSafe.clean(loginId));
            return ResponseEntity.status(HttpStatus.LOCKED)
                    .body("비밀번호 입력 오류가 " + MAX_FAILS + "회가 되어 로그인할 수 없습니다. 본인 확인 후 비밀번호를 다시 등록하세요.");
        }
        // 5편 조치: 저장한 해시값을 읽어, 입력한 비밀번호를 같은 솔트와 반복 횟수로 계산해 비교한다.
        List<String> stored = jdbc.queryForList(
                "SELECT password FROM customer WHERE login_id = ?", String.class, loginId);
        boolean ok = hasher.matches(password, stored.isEmpty() ? dummyHash : stored.get(0)) && !stored.isEmpty();
        if (!ok) {
            // 4편 조치 1: 오류 횟수는 세션이 아니라 DB에 고객별로 센다.
            jdbc.update("UPDATE customer SET fail_count = fail_count + 1 WHERE login_id = ?", loginId);
            // 7편 조치: 비밀번호는 로그에 남기지 않고, 로그인 ID는 줄바꿈 문자를 바꿔 남긴다.
            log.info("로그인 실패 loginId={}", LogSafe.clean(loginId));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인 실패");
        }
        jdbc.update("UPDATE customer SET fail_count = 0 WHERE login_id = ?", loginId);

        // 4편 조치 2: 로그인 전에 쓰던 세션 ID를 버리고 새 ID를 발급한다(세션 고정 방지).
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("loginId", loginId);

        // 4편 조치 3: CSRF 토큰을 만들어 세션에 저장하고, 응답으로 알려 준다.
        String token = UUID.randomUUID().toString();
        session.setAttribute(CsrfInterceptor.SESSION_KEY, token);
        return ResponseEntity.ok(Map.of("loginId", loginId, "csrfToken", token));
    }
}
