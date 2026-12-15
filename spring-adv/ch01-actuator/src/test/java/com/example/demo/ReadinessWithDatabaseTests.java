package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.annotation.DirtiesContext;

/**
 * 「readiness에 DB 검사 추가」 절. readiness 그룹에 db 를 넣고 DB 를 멈추면 readiness 가 503 이 된다.
 * DB 를 멈추므로 다른 테스트와 같은 컨테이너를 쓰지 않고, 이 클래스만의 컨테이너를 띄운다.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"management.endpoint.health.group.readiness.include=readinessState,db",
		"management.endpoint.health.group.readiness.show-details=always",
		// DB 가 멈춘 뒤 커넥션을 기다리는 시간. 기본값(30초) 대신 2초로 줄여 테스트 시간을 줄인다.
		"spring.datasource.hikari.connection-timeout=2000" })
@DirtiesContext
class ReadinessWithDatabaseTests {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"));

	@LocalServerPort
	int port;

	@Test
	void readinessFailsWhenDatabaseStops() throws Exception {
		HttpResponse<String> before = Http.get(this.port, "/actuator/health/readiness");
		assertThat(before.statusCode()).isEqualTo(200);
		assertThat(before.body()).isEqualTo("{\"components\":{\"db\":{\"details\":{\"database\":\"PostgreSQL\","
				+ "\"validationQuery\":\"isValid()\"},\"status\":\"UP\"},\"readinessState\":{\"status\":\"UP\"}},\"status\":\"UP\"}");

		// 글의 docker stop act-pg 와 같다. 컨테이너를 지우지 않고 멈춘다.
		postgres.getDockerClient().stopContainerCmd(postgres.getContainerId()).exec();

		// 풀에 남아 있던 커넥션이 정리되면 새 커넥션을 얻지 못한다는 오류가 상세 정보에 나온다.
		// 멈춘 직후의 첫 조회는 검증(isValid)만 실패할 수 있어, 글과 같은 응답이 나올 때까지 몇 번 조회한다.
		String expected = "{\"components\":{\"db\":{\"details\":{\"error\":"
				+ "\"org.springframework.jdbc.CannotGetJdbcConnectionException: Failed to obtain JDBC Connection\"},"
				+ "\"status\":\"DOWN\"},\"readinessState\":{\"status\":\"UP\"}},\"status\":\"DOWN\"}";
		HttpResponse<String> after = Http.get(this.port, "/actuator/health/readiness");
		for (int i = 0; i < 10 && !after.body().equals(expected); i++) {
			assertThat(after.statusCode()).isEqualTo(503);
			Thread.sleep(500);
			after = Http.get(this.port, "/actuator/health/readiness");
		}
		assertThat(after.statusCode()).isEqualTo(503);
		assertThat(after.body()).isEqualTo(expected);

		// liveness 에는 db 검사가 없으므로 그대로 200 이다. 그래서 DB 장애로 컨테이너가 다시 시작되지 않는다.
		assertThat(Http.get(this.port, "/actuator/health/liveness").statusCode()).isEqualTo(200);
	}

}
