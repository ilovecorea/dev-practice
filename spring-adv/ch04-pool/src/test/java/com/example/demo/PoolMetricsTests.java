package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

/**
 * 「실습 준비」 절과 「Tomcat 스레드 지표」 절. 기본 설정에서는 HikariCP 지표만 있고 Tomcat 스레드 지표는 없다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class PoolMetricsTests {

	@LocalServerPort
	int port;

	@Test
	void ordersRunsQuery() throws Exception {
		assertThat(Http.get(this.port, "/orders?ms=50").body()).isEqualTo("ok");
	}

	@Test
	void tomcatThreadMetricsAreMissingByDefault() throws Exception {
		Http.get(this.port, "/orders?ms=0");
		assertThat(Metrics.names(this.port)).contains("hikaricp.connections", "hikaricp.connections.acquire",
				"hikaricp.connections.active", "hikaricp.connections.creation", "hikaricp.connections.idle",
				"hikaricp.connections.max", "hikaricp.connections.min", "hikaricp.connections.pending",
				"hikaricp.connections.timeout", "hikaricp.connections.usage", "tomcat.sessions.active.current")
			.doesNotContain("tomcat.threads.busy", "tomcat.threads.config.max");
		// HikariCP 의 기본 풀 크기는 10개다.
		assertThat(Metrics.value(this.port, "hikaricp.connections.max", "VALUE")).isEqualTo(10.0);
	}

}
