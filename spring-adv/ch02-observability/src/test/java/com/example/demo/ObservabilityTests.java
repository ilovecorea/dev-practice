package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.TestSocketUtils;

/**
 * 2편의 지표와 분산 추적을 한 앱으로 확인한다.
 * 주문 앱이 재고 앱 대신 자기 자신의 /stock 을 호출하게 해, 두 요청이 같은 추적으로 묶이는지 본다.
 */
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
// 테스트에서는 지표와 추적 내보내기가 기본으로 꺼져 있으므로 켠다.
@AutoConfigureMetrics
@AutoConfigureTracing
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@DirtiesContext
class ObservabilityTests {

	// 글의 obs-jaeger 와 같은 이미지. 4318 은 OTLP(HTTP) 수신, 16686 은 조회 API 포트다.
	@Container
	static GenericContainer<?> jaeger = new GenericContainer<>("jaegertracing/jaeger:2.23.0")
		.withExposedPorts(4318, 16686)
		.waitingFor(Wait.forHttp("/").forPort(16686));

	// 고정 포트 대신 빈 포트를 하나 골라, 앱 포트와 재고 주소(inventory.url)에 함께 쓴다.
	static final int PORT = TestSocketUtils.findAvailableTcpPort();

	@DynamicPropertySource
	static void properties(DynamicPropertyRegistry registry) {
		registry.add("server.port", () -> PORT);
		registry.add("inventory.url", () -> "http://localhost:" + PORT);
		registry.add("management.opentelemetry.tracing.export.otlp.endpoint",
				() -> "http://" + jaeger.getHost() + ":" + jaeger.getMappedPort(4318) + "/v1/traces");
	}

	@Test
	void metricsTracesAndLogs(CapturedOutput output) throws Exception {
		// 주문 8건. 짝수 번호는 vip, 홀수 번호는 normal 등급이다.
		for (int i = 1; i <= 8; i++) {
			HttpResponse<String> order = Http.get(PORT, "/orders/" + i);
			assertThat(order.body()).isEqualTo("order " + i + ", stock 7, price " + (i * 1000));
		}

		// 지표: 직접 만든 카운터와 Observation 이 만든 타이머, RestClient 의 호출 지표
		String prometheus = Http.get(PORT, "/actuator/prometheus").body();
		List<String> lines = prometheus.lines().toList();
		assertThat(lines).contains("# HELP orders_placed_total 주문 접수 건수", "# TYPE orders_placed_total counter",
				"orders_placed_total 8.0", "order_price_seconds_count{error=\"none\",grade=\"normal\"} 4",
				"order_price_seconds_count{error=\"none\",grade=\"vip\"} 4",
				"http_client_requests_seconds_count{client_name=\"localhost\",error=\"none\",exception=\"none\","
						+ "method=\"GET\",outcome=\"SUCCESS\",status=\"200\",uri=\"/stock/{id}\"} 8",
				"http_server_requests_seconds_count{error=\"none\",exception=\"none\",method=\"GET\","
						+ "outcome=\"SUCCESS\",status=\"200\",uri=\"/orders/{id}\"} 8");

		// 로그의 추적 ID: 주문 로그와 재고 로그에 같은 32자리 추적 ID 가 찍힌다.
		String orderTrace = traceIdOf(output.getOut(), "주문 2 접수");
		String stockTrace = traceIdOf(output.getOut(), "재고 2 조회");
		assertThat(orderTrace).hasSize(32).isEqualTo(stockTrace);

		// Jaeger: 같은 추적에 주문 요청, 재고 호출, 가격 계산 스팬이 모두 저장된다.
		String jaegerApi = "http://" + jaeger.getHost() + ":" + jaeger.getMappedPort(16686);
		String trace = "";
		for (int i = 0; i < 30 && !trace.contains("order.price"); i++) {
			Thread.sleep(1000);
			trace = Http.get(jaeger.getHost(), jaeger.getMappedPort(16686), "/api/v3/traces/" + orderTrace).body();
		}
		assertThat(trace).contains("\"http get /orders/{id}\"", "\"http get /stock/{id}\"", "\"order.price\"");
		assertThat(Http.get(jaeger.getHost(), jaeger.getMappedPort(16686), "/api/v3/services").body())
			.as(jaegerApi + " 의 서비스 목록")
			.contains("\"order\"");
	}

	// 「주문 2 접수」 같은 로그 줄에서 [추적 ID,스팬 ID] 의 추적 ID 를 꺼낸다.
	static String traceIdOf(String log, String message) {
		Matcher m = Pattern.compile("\\[([0-9a-f]{32}),([0-9a-f]{16})\\] " + message).matcher(log);
		assertThat(m.find()).as("로그에 '%s' 줄이 있어야 한다", message).isTrue();
		return m.group(1);
	}

}
