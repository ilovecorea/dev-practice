package com.example.demo.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 3편 "@Configuration과 @Bean": 직접 고칠 수 없는 JDK 클래스(Clock)를 빈으로 등록한다.
@Configuration
public class AppConfig {

	@Bean
	public Clock clock() {
		return Clock.system(ZoneId.of("Asia/Seoul"));
	}
}
