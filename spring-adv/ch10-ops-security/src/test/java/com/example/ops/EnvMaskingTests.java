package com.example.ops;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalManagementPort;

/**
 * 「환경 정보의 값 마스킹」 절. 값을 보여 주지 않는 설정이면 인증한 사용자에게도 값이 ****** 로 가려진다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"management.server.port=0", "management.endpoint.env.show-values=never",
		"app.payment.api-key=" + ActuatorAccessTests.API_KEY,
		"spring.security.user.password=" + ActuatorAccessTests.PASSWORD })
class EnvMaskingTests {

	@LocalManagementPort
	int managementPort;

	@Test
	void valuesAreMasked() throws Exception {
		var env = Http.get(this.managementPort, "/actuator/env/app.payment.api-key", "ops",
				ActuatorAccessTests.PASSWORD);
		assertThat(env.body()).contains("\"value\":\"******\"").doesNotContain(ActuatorAccessTests.API_KEY);
	}

}
