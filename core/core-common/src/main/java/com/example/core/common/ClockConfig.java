package com.example.core.common;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 현재 시각. core.now 를 주면 그 시각에 고정한다(실습과 테스트용). */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock(@Value("${core.now:}") String now) {
        ZoneId zone = ZoneId.of("Asia/Seoul");
        if (now.isBlank()) {
            return Clock.system(zone);
        }
        return Clock.fixed(LocalDateTime.parse(now).atZone(zone).toInstant(), zone);
    }
}
