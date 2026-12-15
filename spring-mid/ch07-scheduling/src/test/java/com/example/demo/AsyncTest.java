package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 원고의 "비동기 실행"과 "MDC 전달" 절을 테스트로 옮겼다. 로그를 잡아 스레드 이름과 requestId 를 확인한다.
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class AsyncTest {

	@Autowired
	MockMvcTester mvc;

	long millisOf(Runnable call) {
		long start = System.nanoTime();
		call.run();
		return (System.nanoTime() - start) / 1_000_000;
	}

	@Test
	void 메일은_task_스레드에서_따로_보내고_요청_ID가_전달된다(CapturedOutput output) {
		long elapsed = millisOf(() -> assertThat(mvc.post().uri("/orders/O-send")).hasStatusOk()
			.bodyJson().extractingPath("$.status").isEqualTo("ORDERED"));
		assertThat(elapsed).isLessThan(500);

		await().atMost(Duration.ofSeconds(5)).until(() -> output.getOut().contains("메일 발송 끝 orderId=O-send"));
		LogLines logs = LogLines.of(output.getOut());
		var saved = logs.first("주문 저장 orderId=O-send");
		var mail = logs.first("메일 발송 시작 orderId=O-send");
		assertThat(mail.thread()).startsWith("task-");
		// MdcTaskDecorator 가 요청 스레드의 MDC 를 작업 스레드로 복사했으므로 requestId 가 같다.
		assertThat(mail.requestId()).isNotEmpty().isEqualTo(saved.requestId());
	}

	@Test
	void 같은_클래스_안에서_호출하면_요청_스레드에서_동기로_실행된다(CapturedOutput output) {
		long elapsed = millisOf(() -> assertThat(mvc.post().uri("/orders/O-self?mode=self")).hasStatusOk());

		assertThat(elapsed).isGreaterThanOrEqualTo(1000);
		LogLines logs = LogLines.of(output.getOut());
		assertThat(logs.first("메일 발송 시작 orderId=O-self").thread())
			.isEqualTo(logs.first("주문 저장 orderId=O-self").thread());
	}

	@Test
	void void_메서드의_예외는_호출한_쪽에_전달되지_않고_로그로만_남는다(CapturedOutput output) {
		assertThat(mvc.post().uri("/orders/O-fail?mode=fail")).hasStatusOk();

		await().atMost(Duration.ofSeconds(5)).until(() -> output.getOut()
			.contains("Unexpected exception occurred invoking async method"));
		assertThat(output.getOut()).contains("메일 서버 오류 orderId=O-fail");
	}

	@Test
	void CompletableFuture를_반환하면_두_조회를_동시에_실행한다() {
		long elapsed = millisOf(() -> assertThat(mvc.post().uri("/points")).hasStatusOk()
			.bodyJson().extractingPath("$.points").isEqualTo("C1:1200,C2:1200"));

		// 1초 걸리는 조회 두 건이 동시에 실행되므로 2초가 아니라 약 1초에 끝난다.
		assertThat(elapsed).isBetween(900L, 1800L);
	}
}
