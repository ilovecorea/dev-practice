package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * 「메인 클래스의 위치」 절. 메인 클래스를 com.example.shop 에 두면 세 모듈의 빈을 모두 찾아 앱이 시작되고,
 * infra 모듈의 JdbcOrderRepository 가 DB 에서 주문을 읽는다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(ShopApplicationTests.Containers.class)
class ShopApplicationTests {

	@TestConfiguration(proxyBeanMethods = false)
	static class Containers {

		// 글의 shop-pg 와 같은 이미지. 시작할 때 orders.sql 로 테이블과 주문 1건을 만든다.
		@Bean
		@ServiceConnection
		PostgreSQLContainer postgres() {
			return new PostgreSQLContainer(DockerImageName.parse("postgres:18")).withInitScript("orders.sql");
		}

	}

	@LocalServerPort
	int port;

	@Test
	void findsOrderThroughAllModules() throws Exception {
		HttpResponse<String> response = HttpClient.newHttpClient()
			.send(HttpRequest.newBuilder(URI.create("http://localhost:" + this.port + "/orders/1")).build(),
					HttpResponse.BodyHandlers.ofString());
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).isEqualTo("{\"id\":1,\"item\":\"키보드\",\"quantity\":2}");
	}

}
