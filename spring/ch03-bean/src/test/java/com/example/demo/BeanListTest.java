package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

// 3편: bootRun 과 같이 애플리케이션을 시작하고 끝내며 콘솔 출력을 확인한다.
@ExtendWith(OutputCaptureExtension.class)
class BeanListTest {

	@Test
	void 시작할_때_빈_목록과_콜백을_출력한다(CapturedOutput output) {
		// 8080 포트는 쓰지 않는다(server.port=0 은 무작위 포트).
		try (ConfigurableApplicationContext context = SpringApplication.run(DemoApplication.class,
				"--server.port=0")) {
			// "빈 목록 확인하기"의 출력 줄. 글은 이 장의 다른 예제를 넣기 전에 출력했으므로
			// 이 프로젝트에서는 traceId, reportService 같은 줄이 더 나온다.
			assertThat(output).contains("bean count: ");
			assertThat(output.getOut())
				.containsPattern("demoApplication : DemoApplication\\$\\$SpringCGLIB\\$\\$0")
				.containsPattern("appConfig : AppConfig\\$\\$SpringCGLIB\\$\\$0")
				.contains("emailSender : EmailSender")
				.contains("smsSender : SmsSender")
				.contains("orderController : OrderController")
				.contains("orderService : OrderService")
				.contains("clock : SystemClock");

			// "여러 빈을 모두 주입받기"
			assertThat(output.getOut()).contains("list: 2, map keys: [emailSender, smsSender]");

			// "초기화와 종료 콜백": 생성자 다음에 @PostConstruct 가 불린다.
			assertThat(output.getOut()).containsSubsequence("1. constructor", "2. @PostConstruct: open connections");
			assertThat(output.getOut()).doesNotContain("3. @PreDestroy");
		}
		// 컨텍스트를 닫으면 @PreDestroy 가 불린다.
		assertThat(output.getOut()).contains("3. @PreDestroy: close connections");
	}
}
