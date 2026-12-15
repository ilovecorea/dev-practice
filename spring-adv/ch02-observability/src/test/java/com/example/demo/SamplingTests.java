package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.TestSocketUtils;

/**
 * 「샘플링 비율」 절. 비율을 0.1 로 낮춰도 로그에는 모든 요청의 추적 ID 가 찍힌다.
 * 저장되는 추적 수는 확률이라 실행마다 달라지므로 여기서는 확인하지 않는다.
 */
@ExtendWith(OutputCaptureExtension.class)
// 테스트에서는 지표와 추적 내보내기가 기본으로 꺼져 있으므로 켠다.
@AutoConfigureTracing
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
		properties = "management.tracing.sampling.probability=0.1")
@DirtiesContext
class SamplingTests {

	static final int PORT = TestSocketUtils.findAvailableTcpPort();

	@DynamicPropertySource
	static void properties(DynamicPropertyRegistry registry) {
		registry.add("server.port", () -> PORT);
		registry.add("inventory.url", () -> "http://localhost:" + PORT);
		// 추적을 받을 곳이 없어도 된다. 보내지 못한 추적은 버려진다.
		registry.add("management.opentelemetry.tracing.export.otlp.endpoint", () -> "http://localhost:" + PORT + "/v1/traces");
	}

	@Test
	void everyRequestHasTraceIdInLog(CapturedOutput output) throws Exception {
		for (int i = 1; i <= 20; i++) {
			Http.get(PORT, "/orders/" + i);
		}
		long count = Pattern.compile("\\[[0-9a-f]{32},[0-9a-f]{16}\\] 주문 [0-9]+ 접수").matcher(output.getOut()).results().count();
		assertThat(count).isEqualTo(20);
	}

}
