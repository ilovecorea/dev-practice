package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * 「Tomcat 스레드 수 부족」 절. server.tomcat.mbeanregistry.enabled=true 를 켜야 Tomcat 스레드 지표가 생긴다.
 * 이 설정은 JVM 전체에 한 번만 적용되므로, 앱을 별도 프로세스로 띄워 확인한다.
 */
@Testcontainers
class TomcatThreadMetricsTests {

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:18"));

	@Test
	void tomcatThreadMetricsAppear() throws Exception {
		try (AppProcess app = new AppProcess("--spring.datasource.url=" + postgres.getJdbcUrl(),
				"--spring.datasource.username=" + postgres.getUsername(),
				"--spring.datasource.password=" + postgres.getPassword(), "--server.tomcat.threads.max=20",
				"--spring.datasource.hikari.maximum-pool-size=50", "--server.tomcat.mbeanregistry.enabled=true")) {
			Http.get(app.port, "/orders?ms=0");
			assertThat(Metrics.names(app.port)).contains("tomcat.threads.busy", "tomcat.threads.config.max");
			assertThat(Metrics.value(app.port, "tomcat.threads.config.max", "VALUE")).isEqualTo(20.0);
			assertThat(Metrics.value(app.port, "hikaricp.connections.max", "VALUE")).isEqualTo(50.0);
		}
	}

}
