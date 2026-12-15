package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

// 11편 "기본 로그 형식", "로그 수준 설정", "MDC로 요청 ID 기록"
@ExtendWith(OutputCaptureExtension.class)
class LogFormatTest {

	// 시각, 수준, [요청 ID], PID, ---, [order], [스레드 이름 15자], 로거 이름, 메시지
	static final String PREFIX = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}(Z|[+-]\\d{2}:\\d{2}) ";
	static final String MIDDLE = " \\d+ --- \\[order\\] \\[[\\w -]{15}\\] com\\.example\\.demo\\.OrderController\\s+: ";

	@Test
	void 기본_형식과_요청_ID(CapturedOutput output) throws Exception {
		// logback-spring.xml 을 만들기 전 단계: 로그 수준은 INFO
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-default.xml")) {
			HttpResponse<String> ok = app.get("/orders/7");
			assertThat(ok.body()).isEqualTo("order-7");
			String requestId = ok.headers().firstValue("X-Request-Id").orElseThrow();
			assertThat(requestId).matches("[0-9a-f]{8}");
			assertThat(app.get("/orders/0").body()).isEqualTo("invalid");
			assertThat(app.get("/orders/3/fail").body()).isEqualTo("fail");

			assertThat(output.getOut())
				.containsPattern(PREFIX + " INFO \\[" + requestId + "\\]" + MIDDLE + "주문 조회 완료: id=7")
				.containsPattern(PREFIX + " WARN \\[[0-9a-f]{8}\\]" + MIDDLE + "잘못된 주문 번호: id=0")
				.containsPattern(PREFIX + "ERROR \\[[0-9a-f]{8}\\]" + MIDDLE + "주문 처리 실패: id=3")
				.contains("java.lang.IllegalStateException: 재고 시스템 응답 없음")
				.contains("at com.example.demo.OrderController.fail(OrderController.java:28)")
				// INFO 수준이라 DEBUG 로그는 나오지 않는다.
				.doesNotContain("주문 조회 시작");
		}
	}

	@Test
	void 로그_수준을_debug로_낮추면_DEBUG_로그가_나온다(CapturedOutput output) throws Exception {
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-default.xml",
				"--logging.level.com.example.demo=debug")) {
			app.get("/orders/7");
			assertThat(output.getOut())
				.containsPattern(PREFIX + "DEBUG \\[[0-9a-f]{8}\\]" + MIDDLE + "주문 조회 시작: id=7");
		}
	}
}
