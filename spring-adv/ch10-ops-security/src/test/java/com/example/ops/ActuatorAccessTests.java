package com.example.ops;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 「관리 포트 분리」 절과 「사용자별 접근 결과」 절.
 * 글의 9090 포트 대신 무작위 관리 포트(0)를 쓴다. 비밀값은 글의 환경 변수 대신 테스트 속성으로 넘긴다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"management.server.port=0", "app.payment.api-key=" + ActuatorAccessTests.API_KEY,
		"spring.security.user.password=" + ActuatorAccessTests.PASSWORD })
class ActuatorAccessTests {

	// 실습용 값. 실제 키와 비밀번호가 아니다.
	static final String API_KEY = "sk-test-7f3a9c2e51"; // gitleaks:allow (글에 실린 실습용 값)

	static final String PASSWORD = "ops-pass-2026";

	@LocalServerPort
	int port;

	@LocalManagementPort
	int managementPort;

	@Test
	void actuatorIsOnlyOnManagementPort() throws Exception {
		assertThat(Http.get(this.port, "/actuator/health").statusCode()).isEqualTo(404);
		var health = Http.get(this.managementPort, "/actuator/health");
		assertThat(health.statusCode()).isEqualTo(200);
		assertThat(health.body()).isEqualTo("{\"groups\":[\"liveness\",\"readiness\"],\"status\":\"UP\"}");
	}

	@Test
	void envNeedsActuatorRole() throws Exception {
		String path = "/actuator/env/app.payment.api-key";
		assertThat(Http.get(this.managementPort, path).statusCode()).isEqualTo(401);
		assertThat(Http.get(this.managementPort, path, "ops", "wrong").statusCode()).isEqualTo(401);

		var env = Http.get(this.managementPort, path, "ops", PASSWORD);
		assertThat(env.statusCode()).isEqualTo(200);
		Map<String, Object> property = JsonPath.read(env.body(), "$.property");
		// ACTUATOR 역할을 가진 사용자에게는 값이 그대로 보인다(show-values: when-authorized).
		assertThat(property).containsEntry("value", API_KEY);
	}

	@Test
	void businessEndpointIsOpen() throws Exception {
		var keyLength = Http.get(this.port, "/payment/key-length");
		assertThat(keyLength.statusCode()).isEqualTo(200);
		assertThat(keyLength.body()).isEqualTo("18");
	}

}
