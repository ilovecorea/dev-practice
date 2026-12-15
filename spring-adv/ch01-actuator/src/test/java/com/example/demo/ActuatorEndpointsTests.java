package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.Map;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/**
 * 「Actuator 기본 엔드포인트」 절과 「그룹별 검사 항목」 절의 응답을 확인한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"management.endpoint.health.show-details=always",
		// 그룹의 구성은 그룹별 show-details 를 켜야 보인다.
		"management.endpoint.health.group.liveness.show-details=always",
		"management.endpoint.health.group.readiness.show-details=always" })
@Import(TestcontainersConfiguration.class)
class ActuatorEndpointsTests {

	@LocalServerPort
	int port;

	@Test
	void onlyHealthIsExposedByDefault() throws Exception {
		// 기본으로 HTTP 에 공개되는 엔드포인트는 health 하나다.
		HttpResponse<String> root = Http.get(this.port, "/actuator");
		String base = "http://localhost:" + this.port + "/actuator";
		// 링크의 순서는 실행할 때마다 달라질 수 있으므로(글은 self, health, health-path 순서) 순서를 따지지 않고 비교한다.
		JSONAssert.assertEquals("{\"_links\":{\"self\":{\"href\":\"" + base
				+ "\",\"templated\":false},\"health\":{\"href\":\"" + base
				+ "/health\",\"templated\":false},\"health-path\":{\"href\":\"" + base
				+ "/health/{*path}\",\"templated\":true}}}", root.body(), JSONCompareMode.STRICT);

		// env 는 공개되지 않아 404 를 돌려준다.
		assertThat(Http.get(this.port, "/actuator/env").statusCode()).isEqualTo(404);
	}

	@Test
	void healthShowsComponentsWhenDetailsAreShown() throws Exception {
		HttpResponse<String> health = Http.get(this.port, "/actuator/health");
		assertThat(health.statusCode()).isEqualTo(200);
		assertThat((String) JsonPath.read(health.body(), "$.status")).isEqualTo("UP");
		Map<String, Object> components = JsonPath.read(health.body(), "$.components");
		assertThat(components).containsOnlyKeys("db", "diskSpace", "livenessState", "ping", "readinessState", "ssl");
	}

	@Test
	void livenessAndReadinessGroups() throws Exception {
		// 4.x 는 쿠버네티스가 아닌 환경에서도 두 그룹이 켜져 있다.
		HttpResponse<String> liveness = Http.get(this.port, "/actuator/health/liveness");
		HttpResponse<String> readiness = Http.get(this.port, "/actuator/health/readiness");
		assertThat(liveness.statusCode()).isEqualTo(200);
		assertThat(readiness.statusCode()).isEqualTo(200);
		// show-details=always 이므로 그룹에 들어간 검사 항목이 보인다.
		assertThat(liveness.body()).isEqualTo("{\"components\":{\"livenessState\":{\"status\":\"UP\"}},\"status\":\"UP\"}");
		assertThat(readiness.body()).isEqualTo("{\"components\":{\"readinessState\":{\"status\":\"UP\"}},\"status\":\"UP\"}");
	}

}
