package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

// 11편 "구조화 로그": logging.structured.format.console 값에 따라 로그 한 줄이 JSON 객체 하나로 출력된다.
@ExtendWith(OutputCaptureExtension.class)
class StructuredLogTest {

	@Test
	void ecs(CapturedOutput output) throws Exception {
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-structured.xml",
				"--logging.structured.format.console=ecs")) {
			app.get("/orders/7");
			assertThat(output.getOut())
				.containsPattern("\\{\"@timestamp\":\"[^\"]+Z\",\"log\":\\{\"level\":\"INFO\",\"logger\":\"com.example.demo.OrderController\"\\},"
						+ "\"process\":\\{\"pid\":\\d+,\"thread\":\\{\"name\":\"http-nio-\\d+-exec-\\d+\"\\}\\},"
						+ "\"service\":\\{\"name\":\"order\"(,\"version\":\"[^\"]+\")?\\},"
						+ "\"message\":\"주문 조회 완료: id=7\",\"requestId\":\"[0-9a-f]{8}\",\"ecs\":\\{\"version\":\"8.11\"\\}\\}");
		}
	}

	@Test
	void logstash(CapturedOutput output) throws Exception {
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-structured.xml",
				"--logging.structured.format.console=logstash")) {
			app.get("/orders/7");
			assertThat(output.getOut())
				.containsPattern("\"@version\":\"1\",\"message\":\"주문 조회 완료: id=7\",\"logger_name\":\"com.example.demo.OrderController\","
						+ "\"thread_name\":\"http-nio-\\d+-exec-\\d+\",\"level\":\"INFO\",\"level_value\":20000,\"requestId\":\"[0-9a-f]{8}\"");
		}
	}

	@Test
	void gelf(CapturedOutput output) throws Exception {
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-structured.xml",
				"--logging.structured.format.console=gelf")) {
			app.get("/orders/7");
			assertThat(output.getOut())
				.contains("\"version\":\"1.1\",\"short_message\":\"주문 조회 완료: id=7\"")
				.contains("\"_level_name\":\"INFO\"")
				.contains("\"host\":\"order\"")
				.contains("\"_log_logger\":\"com.example.demo.OrderController\"")
				.containsPattern("\"_requestId\":\"[0-9a-f]{8}\"");
		}
	}

	@Test
	void 스택_트레이스_길이_제한(CapturedOutput output) throws Exception {
		try (RunningApp app = new RunningApp("--logging.config=classpath:logback-structured.xml",
				"--logging.structured.format.console=ecs",
				"--logging.structured.json.stacktrace.max-throwable-depth=3")) {
			app.get("/orders/3/fail");
			assertThat(output.getOut())
				.contains("\"error\":{\"type\":\"java.lang.IllegalStateException\",\"message\":\"재고 시스템 응답 없음\","
						+ "\"stack_trace\":\"java.lang.IllegalStateException: 재고 시스템 응답 없음\\n\\tat com.example.demo.OrderController.fail(OrderController.java:28)\\n")
				.containsPattern("\\\\t\\.\\.\\. \\d+ filtered\\\\n\"\\}");
		}
	}
}
