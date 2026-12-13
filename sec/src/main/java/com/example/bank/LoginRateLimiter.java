package com.example.bank;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// 10편 조치: 접속한 IP별로 1분 동안 받는 로그인 요청 수를 제한한다.
// 4편의 계정 잠금은 같은 ID를 반복하는 공격만 막으므로, ID를 바꿔 가며 같은 비밀번호를 넣는 공격을 여기서 막는다.
@Component
public class LoginRateLimiter implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(LoginRateLimiter.class);
    static final int LIMIT_PER_MINUTE = 10;
    private static final long WINDOW_MILLIS = 60_000;

    private final Clock clock;
    // IP별로 [구간 시작 시각, 요청 수]를 저장한다. 서버가 여러 대면 이 값을 서버끼리 나눠 쓰지 않으므로
    // 공유 저장소나 웹 방화벽의 요청 수 제한과 함께 쓴다.
    private final Map<String, long[]> windows = new ConcurrentHashMap<>();

    @Autowired
    public LoginRateLimiter() {
        this(Clock.systemUTC());
    }

    LoginRateLimiter(Clock clock) {
        this.clock = clock;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 8편: X-Forwarded-For 같은 요청 헤더는 사용자가 바꿀 수 있으므로, 접속한 주소를 쓴다.
        String ip = request.getRemoteAddr();
        if (allow(ip)) {
            return true;
        }
        log.warn("로그인 요청 수 초과 ip={}", LogSafe.clean(ip));
        response.setHeader("Retry-After", "60");
        response.sendError(429, "로그인 요청이 너무 많습니다. 잠시 후 다시 시도하세요.");
        return false;
    }

    boolean allow(String ip) {
        long now = clock.millis();
        // IP가 많아져도 메모리가 계속 늘지 않게, 구간이 끝난 IP는 지운다.
        if (windows.size() > 10_000) {
            windows.values().removeIf(v -> now - v[0] >= WINDOW_MILLIS);
        }
        long[] w = windows.compute(ip, (k, v) -> {
            if (v == null || now - v[0] >= WINDOW_MILLIS) {
                return new long[] {now, 1};
            }
            v[1]++;
            return v;
        });
        return w[1] <= LIMIT_PER_MINUTE;
    }
}
