package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/**
 * 설정을 더하지 않은 상태의 health 응답. 글의 첫 curl 출력과 같다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class DefaultHealthTests {

	@LocalServerPort
	int port;

	@Test
	void healthShowsGroupsAndStatus() throws Exception {
		HttpResponse<String> health = Http.get(this.port, "/actuator/health");
		assertThat(health.statusCode()).isEqualTo(200);
		assertThat(health.body()).isEqualTo("{\"groups\":[\"liveness\",\"readiness\"],\"status\":\"UP\"}");

		assertThat(Http.get(this.port, "/actuator/health/liveness").body()).isEqualTo("{\"status\":\"UP\"}");
		assertThat(Http.get(this.port, "/actuator/health/readiness").body()).isEqualTo("{\"status\":\"UP\"}");
	}

}
