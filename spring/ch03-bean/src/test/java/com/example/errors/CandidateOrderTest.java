package com.example.errors;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Fallback;
import org.springframework.context.annotation.Primary;

import com.example.demo.notification.NotificationSender;

// 3편 "주입할 빈을 고르는 순서": @Qualifier, @Primary, @Fallback, 파라미터 이름의 순서로 후보를 좁힌다.
class CandidateOrderTest {

	@Test
	void Primary가_파라미터_이름보다_먼저_적용된다() {
		// EmailSender 에 @Primary, 생성자 파라미터 이름은 smsSender
		new ApplicationContextRunner()
			.withBean("emailSender", PrimaryEmail.class)
			.withBean("smsSender", PlainSms.class)
			.withBean(ByParamSms.class)
			.run(context -> assertThat(context.getBean(ByParamSms.class).sender).isInstanceOf(PrimaryEmail.class));
	}

	@Test
	void Fallback이_붙은_빈은_다른_빈이_있으면_빠진다() {
		// EmailSender 에 @Fallback, 생성자 파라미터 이름은 emailSender
		new ApplicationContextRunner()
			.withBean("emailSender", FallbackEmail.class)
			.withBean("smsSender", PlainSms.class)
			.withBean(ByParamEmail.class)
			.run(context -> assertThat(context.getBean(ByParamEmail.class).sender).isInstanceOf(PlainSms.class));
	}

	@Test
	void Qualifier가_Primary보다_먼저_적용된다() {
		new ApplicationContextRunner()
			.withBean("emailSender", PrimaryEmail.class)
			.withBean("smsSender", PlainSms.class)
			.withBean(ByQualifier.class)
			.run(context -> assertThat(context.getBean(ByQualifier.class).sender).isInstanceOf(PlainSms.class));
	}

	@Primary
	static class PrimaryEmail implements NotificationSender {
		@Override
		public String send(String message) {
			return "email: " + message;
		}
	}

	@Fallback
	static class FallbackEmail implements NotificationSender {
		@Override
		public String send(String message) {
			return "email: " + message;
		}
	}

	static class PlainSms implements NotificationSender {
		@Override
		public String send(String message) {
			return "sms: " + message;
		}
	}

	static class ByParamSms {
		final NotificationSender sender;

		ByParamSms(NotificationSender smsSender) {
			this.sender = smsSender;
		}
	}

	static class ByParamEmail {
		final NotificationSender sender;

		ByParamEmail(NotificationSender emailSender) {
			this.sender = emailSender;
		}
	}

	static class ByQualifier {
		final NotificationSender sender;

		ByQualifier(@Qualifier("smsSender") NotificationSender sender) {
			this.sender = sender;
		}
	}
}
