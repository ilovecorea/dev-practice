package com.example.demo.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class AuditConfig {

	private static final Logger log = LoggerFactory.getLogger(AuditConfig.class);

	// audit.enabled=true 일 때만 만드는 빈
	// Spring AOT 로 실행하면 빌드할 때의 속성으로 이미 정해져 있어, 실행할 때 속성을 줘도 만들지 않는다.
	@Bean
	@ConditionalOnProperty("audit.enabled")
	AuditLogger auditLogger() {
		log.info("감사 로그 빈을 만들었습니다");
		return new AuditLogger();
	}

	static class AuditLogger {
	}
}
