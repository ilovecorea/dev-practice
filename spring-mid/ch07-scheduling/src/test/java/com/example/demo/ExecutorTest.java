package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.RejectedExecutionException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.context.WebApplicationContext;

// 원고의 "실행기 설정"과 "앱 종료와 남은 작업" 절. 설정을 바꿔 가며 앱을 직접 띄우고 닫는다.
@ExtendWith(OutputCaptureExtension.class)
class ExecutorTest {

	static ConfigurableApplicationContext start(String... args) {
		return new SpringApplicationBuilder(DemoApplication.class).run(args);
	}

	static MockMvcTester mvc(ConfigurableApplicationContext context) {
		return MockMvcTester.from((WebApplicationContext) context);
	}

	@Test
	void 기본_실행기는_스레드_8개로_20건을_세_번에_나눠_처리한다(CapturedOutput output) throws Exception {
		try (var context = start("--server.port=0")) {
			assertThat(mvc(context).post().uri("/bulk?count=20")).hasStatusOk();
			Thread.sleep(3500);
		}
		LogLines logs = LogLines.of(output.getOut());
		var done = logs.containing("메일 발송 끝 orderId=B");
		assertThat(done).hasSize(20);
		assertThat(done.stream().map(LogLines.Line::thread).distinct()).hasSize(8);
		// 발송 1건에 1초가 걸리므로, 끝난 시각을 0.5초 넘게 벌어지는 곳에서 나누면 8건, 8건, 4건이다.
		List<LocalTime> times = done.stream().map(LogLines.Line::time).sorted().toList();
		List<Integer> groups = new ArrayList<>(List.of(1));
		for (int i = 1; i < times.size(); i++) {
			if (Duration.between(times.get(i - 1), times.get(i)).toMillis() > 500) {
				groups.add(1);
			}
			else {
				groups.set(groups.size() - 1, groups.getLast() + 1);
			}
		}
		assertThat(groups).containsExactly(8, 8, 4);
	}

	@Test
	void 큐가_차고_최대_스레드도_다_쓰면_제출이_거절된다() {
		try (var context = start("--server.port=0", "--spring.task.execution.pool.queue-capacity=5",
				"--spring.task.execution.pool.max-size=10")) {
			// 실제 서버에서는 500 응답이 돌아간다. MockMvc 는 처리되지 않은 예외를 그대로 돌려준다.
			// TaskRejectedException 은 RejectedExecutionException 을 상속한다.
			assertThat(mvc(context).post().uri("/bulk?count=20")).hasFailed()
				.failure().hasRootCauseInstanceOf(RejectedExecutionException.class)
				.hasMessageContaining("TaskRejectedException");
		}
	}

	@Test
	void 종료_신호를_받으면_큐에_남은_작업까지_처리한_뒤_종료한다(CapturedOutput output) throws Exception {
		var context = start("--server.port=0");
		assertThat(mvc(context).post().uri("/bulk?count=20")).hasStatusOk();
		Thread.sleep(300);
		context.close();

		LogLines logs = LogLines.of(output.getOut());
		assertThat(logs.containing("메일 발송 시작 orderId=B")).hasSize(20);
		assertThat(logs.containing("메일 발송 끝 orderId=B")).hasSize(20);
	}
}
