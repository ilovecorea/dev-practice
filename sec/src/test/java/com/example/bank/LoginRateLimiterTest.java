package com.example.bank;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

// 10편: IP별로 1분에 10번까지만 로그인 요청을 받고, 1분이 지나면 다시 받는지 확인한다.
class LoginRateLimiterTest {
    @Test
    void limitsPerIpAndResetsAfterOneMinute() {
        MutableClock clock = new MutableClock();
        LoginRateLimiter limiter = new LoginRateLimiter(clock);
        for (int i = 0; i < LoginRateLimiter.LIMIT_PER_MINUTE; i++) {
            assertTrue(limiter.allow("10.0.0.1"));
        }
        assertFalse(limiter.allow("10.0.0.1"));  // 11번째는 거부한다.
        assertTrue(limiter.allow("10.0.0.2"));   // 다른 IP는 따로 센다.
        clock.now = clock.now.plus(Duration.ofSeconds(60));
        assertTrue(limiter.allow("10.0.0.1"));   // 1분이 지나면 다시 받는다.
    }

    static class MutableClock extends Clock {
        Instant now = Instant.parse("2026-12-11T00:00:00Z");

        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }
}
