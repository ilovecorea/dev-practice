package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

// 11편 "logback-spring.xml의 프로필별 설정"과 "logback.xml과 logback-spring.xml의 차이"
@ExtendWith(OutputCaptureExtension.class)
class LogbackSpringXmlTest {

	@Test
	void 프로필이_없으면_DEBUG_로그가_기본_형식으로_나온다(CapturedOutput output) throws Exception {
		try (RunningApp app = new RunningApp()) {
			app.get("/orders/7");
			assertThat(output.getOut())
				.containsPattern("DEBUG \\[[0-9a-f]{8}\\] \\d+ --- \\[order\\] \\[[\\w -]{15}\\] com\\.example\\.demo\\.OrderController\\s+: 주문 조회 시작: id=7");
		}
	}

	@Test
	void prod_프로필이면_ECS_JSON으로_나온다(CapturedOutput output) throws Exception {
		try (RunningApp app = new RunningApp("--spring.profiles.active=prod")) {
			app.get("/orders/7");
			assertThat(output.getOut())
				.containsPattern("\"log\":\\{\"level\":\"INFO\",\"logger\":\"com.example.demo.OrderController\"\\}")
				.contains("\"message\":\"주문 조회 완료: id=7\"")
				.doesNotContain("주문 조회 시작");
		}
	}

	@Test
	void Logback이_직접_읽으면_springProfile을_건너뛴다() throws Exception {
		// 같은 내용을 logback.xml 로 두면 Spring 이 시작되기 전에 Logback 이 먼저 읽는다.
		// Logback 만으로 이 파일을 읽어, 남는 경고를 확인한다.
		LoggerContext context = new LoggerContext();
		JoranConfigurator configurator = new JoranConfigurator();
		configurator.setContext(context);
		URL xml = getClass().getClassLoader().getResource("logback-spring.xml");
		configurator.doConfigure(xml);
		assertThat(context.getStatusManager().getCopyOfStatusList())
			.filteredOn(s -> s.getLevel() == Status.WARN)
			.extracting(Status::getMessage)
			.anyMatch(m -> m.startsWith("Ignoring unknown property [springProfile]"));
		context.stop();
	}
}
