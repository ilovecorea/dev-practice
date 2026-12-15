package com.example.demo.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.example.demo.DemoApplication;

// 원고의 "두 앱 실행", "인터페이스로 호출", "오류 응답과 응답 대기 시간" 절을 테스트로 옮겼다.
// 같은 앱을 api 프로필과 client 프로필로 두 번 띄운다. 고정 포트(18090, 18080) 대신 무작위 포트를 쓰고,
// 클라이언트의 rate 그룹 주소를 모의 API 의 포트로 바꾼다.
// /direct 는 주소(localhost:18090)가 코드에 적혀 있으므로 이 테스트에서는 부르지 않는다.
class RateAppIntegrationTest {

	static ConfigurableApplicationContext api;

	static ConfigurableApplicationContext client;

	static final HttpClient http = HttpClient.newHttpClient();

	@BeforeAll
	static void start() {
		api = new SpringApplicationBuilder(DemoApplication.class).run("--spring.profiles.active=api", "--server.port=0");
		client = new SpringApplicationBuilder(DemoApplication.class).run("--spring.profiles.active=client",
				"--server.port=0", "--spring.http.serviceclient.rate.base-url=http://localhost:" + port(api));
	}

	@AfterAll
	static void stop() {
		client.close();
		api.close();
	}

	static String port(ConfigurableApplicationContext context) {
		return context.getEnvironment().getProperty("local.server.port");
	}

	static HttpResponse<String> get(String path) throws Exception {
		return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port(client) + path)).build(),
				HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
	}

	@Test
	void HTTP_인터페이스로_환율을_받는다() throws Exception {
		var response = get("/quotes/USD");
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).isEqualTo("{\"currency\":\"USD\",\"rate\":1385.50,\"baseDate\":\"2026-12-14\"}");
	}

	@Test
	void 외부_API의_404와_500은_502로_바뀐다() throws Exception {
		var notFound = get("/quotes/KRW");
		assertThat(notFound.statusCode()).isEqualTo(502);
		assertThat(notFound.body()).contains("환율 API 오류 status=404", "E404");

		var serverError = get("/quotes/ERR");
		assertThat(serverError.statusCode()).isEqualTo(502);
		assertThat(serverError.body()).contains("환율 API 오류 status=500", "E500");
	}

	@Test
	void 응답_대기_시간_2초를_넘기면_504() throws Exception {
		long start = System.nanoTime();
		var response = get("/quotes/USD?delayMs=5000");
		long elapsedMs = (System.nanoTime() - start) / 1_000_000;

		assertThat(response.statusCode()).isEqualTo(504);
		assertThat(response.body()).contains("ResourceAccessException");
		assertThat(elapsedMs).isBetween(1900L, 4000L);
	}
}
