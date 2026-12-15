package com.example.errors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.example.demo.notification.NotificationSender;
import com.example.demo.order.OrderService;

// 3편 "순환 참조"와 "주입할 빈 지정"의 시작 실패 메시지를 확인한다.
// 이 패키지(com.example.errors)는 DemoApplication 의 컴포넌트 스캔 범위 밖이라, 다른 테스트에 영향을 주지 않는다.
@ExtendWith(OutputCaptureExtension.class)
class InjectionErrorTest {

	@Test
	void 생성자로_서로를_주입받으면_시작에_실패한다(CapturedOutput output) {
		SpringApplication app = new SpringApplication(CycleConfig.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		assertThatThrownBy(app::run).isInstanceOf(Exception.class);
		assertThat(output).contains("The dependencies of some of the beans in the application context form a cycle:")
			.contains("|  memberService")
			.contains("|  pointService")
			.contains("Relying upon circular references is discouraged and they are prohibited by default.");
	}

	@Test
	void 같은_타입의_빈이_둘이면_시작에_실패한다(CapturedOutput output) {
		SpringApplication app = new SpringApplication(TwoSendersConfig.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		assertThatThrownBy(app::run).isInstanceOf(Exception.class);
		assertThat(output)
			.contains("Parameter 0 of constructor in com.example.demo.order.OrderService required a single bean, but 2 were found:")
			.contains("- emailSender: defined in")
			.contains("- smsSender: defined in")
			.contains("Consider marking one of the beans as @Primary, updating the consumer to accept multiple beans, or using @Qualifier to identify the bean that should be consumed");
	}

	// 순환 참조: MemberService 와 PointService 가 생성자로 서로를 받는다.
	@Configuration
	@Import({ MemberService.class, PointService.class })
	static class CycleConfig {
	}

	@Service("memberService")
	static class MemberService {
		MemberService(PointService pointService) {
		}
	}

	@Service("pointService")
	static class PointService {
		PointService(MemberService memberService) {
		}
	}

	// @Primary 가 없는 NotificationSender 두 개와 OrderService
	@Configuration
	@Import({ OrderService.class, EmailSender.class, SmsSender.class })
	static class TwoSendersConfig {
		@Bean
		Clock clock() {
			return Clock.systemDefaultZone();
		}
	}

	@Component("emailSender")
	static class EmailSender implements NotificationSender {
		@Override
		public String send(String message) {
			return "email: " + message;
		}
	}

	@Component("smsSender")
	static class SmsSender implements NotificationSender {
		@Override
		public String send(String message) {
			return "sms: " + message;
		}
	}
}
