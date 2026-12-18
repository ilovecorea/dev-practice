package com.example.inner.core;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 시각을 정해 실행할 수 있게 한다. inner.now=2026-12-17T16:30 처럼 주면 그 시각으로 고정한다(4편). */
@Configuration
public class ClockConfig {
    @Bean
    Clock clock(@Value("${inner.now:}") String now) {
        ZoneId zone = ZoneId.of("Asia/Seoul");
        if (now.isBlank()) {
            return Clock.system(zone);
        }
        return Clock.fixed(LocalDateTime.parse(now).atZone(zone).toInstant(), zone);
    }
}
