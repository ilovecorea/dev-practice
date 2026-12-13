package com.example.bank;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ProfileController {
    private final JdbcTemplate jdbc;
    private final PasswordHasher hasher;

    public ProfileController(JdbcTemplate jdbc, PasswordHasher hasher) {
        this.jdbc = jdbc;
        this.hasher = hasher;
    }

    // 로그인한 고객의 이름과 연락처를 돌려준다.
    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        return jdbc.queryForMap("SELECT login_id, name, phone FROM customer WHERE login_id = ?", loginId(session));
    }

    // 4편 조치: CsrfInterceptor가 토큰을 확인한 요청만 이 메서드에 들어온다.
    // 10편 조치: 연락처는 본인 확인에 쓰는 정보이므로, 바꾸기 전에 비밀번호를 다시 확인한다.
    @PostMapping("/phone")
    public String changePhone(@RequestParam String phone, @RequestParam String password, HttpSession session) {
        String loginId = loginId(session);
        Map<String, Object> row = jdbc.queryForMap(
                "SELECT password, fail_count FROM customer WHERE login_id = ?", loginId);
        if (((Number) row.get("FAIL_COUNT")).intValue() >= LoginController.MAX_FAILS) {
            throw new ResponseStatusException(HttpStatus.LOCKED, "비밀번호 입력 오류 횟수를 넘었습니다.");
        }
        if (!hasher.matches(password, (String) row.get("PASSWORD"))) {
            // 4편: 비밀번호 입력 오류는 로그인과 같은 횟수에 더해 센다.
            jdbc.update("UPDATE customer SET fail_count = fail_count + 1 WHERE login_id = ?", loginId);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "비밀번호가 맞지 않습니다.");
        }
        jdbc.update("UPDATE customer SET phone = ?, fail_count = 0 WHERE login_id = ?", phone, loginId);
        return "연락처 변경 완료: " + phone;
    }

    private static String loginId(HttpSession session) {
        Object id = session.getAttribute("loginId");
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        return (String) id;
    }
}
