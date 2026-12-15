package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 컨테이너 안에서처럼 DB 없이도 앱이 시작하는지 확인한다.
 * 이미지 빌드(docker build, bootBuildImage)는 테스트에서 실행하지 않는다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StartupTests {

	@LocalServerPort
	int port;

	@Test
	void startsWithoutDatabase() throws Exception {
		assertThat(Http.get(this.port, "/actuator/health/liveness").body()).isEqualTo("{\"status\":\"UP\"}");
	}

}
