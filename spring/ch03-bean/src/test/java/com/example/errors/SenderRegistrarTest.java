package com.example.errors;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.example.demo.config.SenderRegistrar;
import com.example.demo.notification.EmailSender;
import com.example.demo.notification.SmsSender;

// 3편 "BeanRegistrar": app.sender 속성에 따라 notificationSender 빈의 클래스가 바뀐다.
class SenderRegistrarTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withUserConfiguration(RegistrarConfig.class);

	@Test
	void 속성이_없으면_EmailSender를_등록한다() {
		runner.run(context -> assertThat(context.getBean("notificationSender")).isInstanceOf(EmailSender.class));
	}

	@Test
	void app_sender가_sms면_SmsSender를_등록한다() {
		runner.withPropertyValues("app.sender=sms")
			.run(context -> assertThat(context.getBean("notificationSender")).isInstanceOf(SmsSender.class));
	}

	@Configuration
	@Import(SenderRegistrar.class)
	static class RegistrarConfig {
	}
}
