package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.TestSocketUtils;

/**
 * 「가상 스레드 켜기」 절과 「synchronized 블록의 고정(pinning)」 절.
 * spring.threads.virtual.enabled=true 로 켜면 요청마다 가상 스레드가 만들어진다.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
		properties = "spring.threads.virtual.enabled=true")
class VirtualThreadTests {

	// 하위 서비스 대신 자기 자신의 /delay 를 호출하도록, 빈 포트 하나를 앱 포트와 downstream.url 에 함께 쓴다.
	static final int PORT = TestSocketUtils.findAvailableTcpPort();

	@DynamicPropertySource
	static void properties(DynamicPropertyRegistry registry) {
		registry.add("server.port", () -> PORT);
		registry.add("downstream.url", () -> "http://localhost:" + PORT);
	}

	@Test
	void requestRunsOnVirtualThread(CapturedOutput output) throws Exception {
		String thread = Http.get(PORT, "/thread").body();
		assertThat(thread).matches("VirtualThread\\[#\\d+,tomcat-handler-\\d+\\]/runnable@ForkJoinPool-1-worker-\\d+");
		assertThat(output).contains("virtual=true");
	}

	@Test
	void ioCallsDownstream() throws Exception {
		assertThat(Http.get(PORT, "/io").body()).isEqualTo("ok");
	}

	@Test
	void synchronizedDoesNotPinOnJava25() {
		// 100건을 동시에 보낸다. 각 요청은 synchronized 안에서 200밀리초 기다린다.
		// Java 24 이상(JEP 491)에서는 기다리는 동안 캐리어 스레드를 반납하므로 금방 모두 끝난다.
		// Java 21 이었다면 캐리어 스레드 수(CPU 코어 수)만큼씩만 처리되어 몇 초가 걸린다.
		long start = System.nanoTime();
		List<CompletableFuture<HttpResponse<String>>> calls = IntStream.range(0, 100)
			.mapToObj(i -> CompletableFuture.supplyAsync(() -> {
				try {
					return Http.get(PORT, "/io-sync");
				}
				catch (Exception ex) {
					throw new IllegalStateException(ex);
				}
			}, command -> Thread.ofVirtual().start(command)))
			.toList();
		calls.forEach(call -> assertThat(call.join().body()).isEqualTo("ok"));
		Duration elapsed = Duration.ofNanos(System.nanoTime() - start);
		assertThat(elapsed).isLessThan(Duration.ofSeconds(3));
	}

}
