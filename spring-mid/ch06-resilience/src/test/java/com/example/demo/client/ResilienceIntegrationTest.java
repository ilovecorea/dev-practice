package com.example.demo.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.example.demo.DemoApplication;

// 원고의 재시도, 전체 응답 시간, 멱등 키, 동시 호출 제한 실습을 테스트로 옮겼다.
// 모의 API(api 프로필)와 클라이언트 앱(client 프로필)을 무작위 포트로 띄운다.
class ResilienceIntegrationTest {

	static ConfigurableApplicationContext api;

	static ConfigurableApplicationContext client;

	static final HttpClient http = HttpClient.newHttpClient();

	@BeforeAll
	static void start() {
		api = new SpringApplicationBuilder(DemoApplication.class).run("--spring.profiles.active=api", "--server.port=0");
		client = new SpringApplicationBuilder(DemoApplication.class).run("--spring.profiles.active=client",
				"--server.port=0", "--spring.http.serviceclient.rate.base-url=" + url(api, ""));
	}

	@AfterAll
	static void stop() {
		client.close();
		api.close();
	}

	static String url(ConfigurableApplicationContext context, String path) {
		return "http://localhost:" + context.getEnvironment().getProperty("local.server.port") + path;
	}

	static HttpResponse<String> send(String method, String url) throws Exception {
		return http.send(HttpRequest.newBuilder(URI.create(url)).method(method, HttpRequest.BodyPublishers.noBody()).build(),
				HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
	}

	static long millisOf(Callable<?> call) throws Exception {
		long start = System.nanoTime();
		call.call();
		return (System.nanoTime() - start) / 1_000_000;
	}

	@Test
	void 두_번_실패하면_세_번째_호출에서_성공하고_세_번_실패하면_502() throws Exception {
		send("POST", url(api, "/admin/fail?times=2"));
		assertThat(send("GET", url(client, "/quotes/USD")).statusCode()).isEqualTo(200);

		send("POST", url(api, "/admin/fail?times=5"));
		var failed = send("GET", url(client, "/quotes/USD"));
		assertThat(failed.statusCode()).isEqualTo(502);
		assertThat(failed.body()).contains("status=503");
		send("POST", url(api, "/admin/fail?times=0"));
	}

	@Test
	void 응답_대기_시간_1초에_재시도_두_번이면_약_3_6초_뒤에_504() throws Exception {
		send("POST", url(api, "/admin/fail?times=0"));
		List<HttpResponse<String>> holder = new ArrayList<>();
		long elapsed = millisOf(() -> holder.add(send("GET", url(client, "/quotes/USD?delayMs=1500"))));

		assertThat(holder.get(0).statusCode()).isEqualTo(504);
		assertThat(elapsed).isBetween(3200L, 5000L);
	}

	@Test
	void timeout_속성은_전체_응답_시간을_줄인다() throws Exception {
		send("POST", url(api, "/admin/fail?times=0"));
		List<HttpResponse<String>> holder = new ArrayList<>();
		long elapsed = millisOf(() -> holder.add(send("GET", url(client, "/budget/USD?delayMs=1500"))));

		assertThat(holder.get(0).statusCode()).isEqualTo(504);
		assertThat(elapsed).isBetween(2000L, 3200L);
	}

	@Test
	void 멱등_키가_없으면_재시도마다_결제가_중복되고_있으면_한_번만_처리된다() throws Exception {
		assertThat(send("POST", url(client, "/pay?amount=10000&delayMs=1500")).statusCode()).isEqualTo(504);
		assertThat(send("POST", url(client, "/pay?amount=20000&delayMs=1500&useKey=true")).statusCode()).isEqualTo(504);

		// 모의 API 는 클라이언트가 포기한 뒤에도 요청을 끝까지 처리하므로, 처리가 끝날 때까지 기다린다.
		await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> assertThat(send("GET", url(api, "/admin/payments")).body())
			.isEqualTo("[\"P1:10000\",\"P2:10000\",\"P3:10000\",\"P4:20000\"]"));
	}

	@Test
	void 동시_호출_제한의_대기_정책은_두_건씩_처리하고_거절_정책은_네_건을_503으로_거절한다() throws Exception {
		send("POST", url(api, "/admin/fail?times=0"));

		List<Integer> limited = concurrently(6, url(client, "/limited/USD?delayMs=800"));
		assertThat(limited).containsOnly(200);

		List<Integer> rejecting = concurrently(6, url(client, "/rejecting/USD?delayMs=800"));
		assertThat(rejecting.stream().filter((code) -> code == 200)).hasSize(2);
		assertThat(rejecting.stream().filter((code) -> code == 503)).hasSize(4);
	}

	static List<Integer> concurrently(int count, String url) throws Exception {
		List<Callable<Integer>> calls = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			calls.add(() -> send("GET", url).statusCode());
		}
		List<Integer> codes = new ArrayList<>();
		try (var executor = Executors.newFixedThreadPool(count)) {
			for (Future<Integer> future : executor.invokeAll(calls)) {
				codes.add(future.get());
			}
		}
		return codes;
	}
}
