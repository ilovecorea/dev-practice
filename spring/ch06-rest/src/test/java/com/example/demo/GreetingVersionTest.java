package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

// 6편 "API 버전 관리"의 표 4: X-API-Version 헤더에 따른 응답
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class GreetingVersionTest {

	@Autowired
	RestTestClient client;

	@Test
	void 헤더가_없으면_1_0() {
		client.get().uri("/greeting").exchange()
			.expectStatus().isOk().expectBody(String.class).isEqualTo("안녕하세요");
	}

	@Test
	void 헤더가_1_0이면_1_0() {
		client.get().uri("/greeting").header("X-API-Version", "1.0").exchange()
			.expectStatus().isOk().expectBody(String.class).isEqualTo("안녕하세요");
	}

	@Test
	void 헤더가_2_0이면_2_0() {
		client.get().uri("/greeting").header("X-API-Version", "2.0").exchange()
			.expectStatus().isOk().expectBody(String.class).isEqualTo("안녕하세요, 2.0 응답입니다");
	}

	@Test
	void 매핑하지_않은_버전과_버전이_아닌_값은_400() {
		client.get().uri("/greeting").header("X-API-Version", "3.0").exchange()
			.expectStatus().isEqualTo(400).expectBody().jsonPath("$.status").isEqualTo(400);
		client.get().uri("/greeting").header("X-API-Version", "abc").exchange()
			.expectStatus().isEqualTo(400).expectBody().jsonPath("$.status").isEqualTo(400);
	}
}
