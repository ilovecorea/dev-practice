package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

/**
 * 「커넥션 대기 시간」 절. 커넥션을 기다리다 connection-timeout 을 넘기면 요청이 500 으로 실패한다.
 * 글은 풀 10개에 동시 요청 400개를 보냈다. 여기서는 풀 2개에 1.5초 걸리는 요청 8개로 줄여 같은 상황을 만든다.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.datasource.hikari.maximum-pool-size=2", "spring.datasource.hikari.connection-timeout=500" })
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class ConnectionTimeoutTests {

	@LocalServerPort
	int port;

	@Test
	void waitingRequestsTimeOut(CapturedOutput output) throws Exception {
		List<Integer> statuses = IntStream.range(0, 8)
			.mapToObj(i -> CompletableFuture.supplyAsync(() -> {
				try {
					return Http.get(this.port, "/orders?ms=1500").statusCode();
				}
				catch (Exception ex) {
					throw new IllegalStateException(ex);
				}
			}))
			.toList()
			.stream()
			.map(CompletableFuture::join)
			.toList();

		// 커넥션을 얻은 요청은 200, 0.5초 안에 얻지 못한 요청은 500 이다.
		assertThat(statuses).contains(200, 500);
		long timeouts = statuses.stream().filter(s -> s == 500).count();
		assertThat(Metrics.value(this.port, "hikaricp.connections.timeout", "COUNT")).isEqualTo((double) timeouts);
		// 기다린 시간은 실행마다 조금씩 다르다(예: 504ms).
		assertThat(output.getOut()).containsPattern("Connection is not available, request timed out after \\d+ms");
	}

}
