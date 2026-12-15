package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

/**
 * 「상태 직접 바꾸기」 절. 애플리케이션 코드에서 readiness 와 liveness 상태를 바꾼다.
 * 상태를 바꾸므로 테스트가 끝나면 컨텍스트를 버린다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AvailabilityStateTests {

	@LocalServerPort
	int port;

	@Test
	void maintenanceTogglesReadiness() throws Exception {
		assertThat(Http.post(this.port, "/maintenance/on").body()).isEqualTo("REFUSING_TRAFFIC");

		HttpResponse<String> readiness = Http.get(this.port, "/actuator/health/readiness");
		assertThat(readiness.statusCode()).isEqualTo(503);
		assertThat(readiness.body()).isEqualTo("{\"status\":\"OUT_OF_SERVICE\"}");

		HttpResponse<String> health = Http.get(this.port, "/actuator/health");
		assertThat(health.statusCode()).isEqualTo(503);
		assertThat(health.body()).isEqualTo("{\"groups\":[\"liveness\",\"readiness\"],\"status\":\"OUT_OF_SERVICE\"}");

		assertThat(Http.post(this.port, "/maintenance/off").body()).isEqualTo("ACCEPTING_TRAFFIC");
		HttpResponse<String> back = Http.get(this.port, "/actuator/health/readiness");
		assertThat(back.statusCode()).isEqualTo(200);
		assertThat(back.body()).isEqualTo("{\"status\":\"UP\"}");
	}

	@Test
	void brokenFailsLiveness() throws Exception {
		assertThat(Http.post(this.port, "/broken").body()).isEqualTo("BROKEN");
		// 쿠버네티스의 liveness probe 는 이 503 을 받고 컨테이너를 다시 시작한다.
		assertThat(Http.get(this.port, "/actuator/health/liveness").statusCode()).isEqualTo(503);
	}

}
