package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

// prod 프로필이면 smtpMailSender, 아니면 consoleMailSender 하나만 등록된다.
@Configuration
public class MailConfig {

	@Bean
	@Profile("prod")
	public MailSender smtpMailSender() {
		return () -> "SMTP 서버로 발송";
	}

	@Bean
	@Profile("!prod")
	public MailSender consoleMailSender() {
		return () -> "콘솔에 출력";
	}
}
