package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

/**
 * 「커넥션 누수 감지」 절. 커넥션을 2초 넘게 쥐고 있으면 경고 로그에 커넥션을 빌린 위치가 남는다.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = "spring.datasource.hikari.leak-detection-threshold=2000")
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class LeakDetectionTests {

	@LocalServerPort
	int port;

	@Test
	void longQueryIsReportedAsLeak(CapturedOutput output) throws Exception {
		assertThat(Http.get(this.port, "/orders?ms=3000").body()).isEqualTo("ok");
		assertThat(output).contains("Connection leak detection triggered for")
			.contains("java.lang.Exception: Apparent connection leak detected")
			.contains("was returned to the pool (unleaked)");
	}

}
