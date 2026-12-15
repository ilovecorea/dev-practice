package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;

// 6편 "버전별 차이"의 표 5 가운데 Spring Boot 2.7 열을 확인한다.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RestDiffTest {

	@Autowired
	TestRestTemplate rest;

	int post(String json) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return rest.postForEntity("/members", new HttpEntity<>(json, headers), String.class).getStatusCode().value();
	}

	@Test
	void 끝에_슬래시가_붙은_URL() {
		post("{\"name\":\"홍길동\",\"email\":\"hong@example.com\",\"age\":30}");
		assertThat(rest.getForEntity("/members/1/", String.class).getStatusCode().value()).isEqualTo(200);
	}

	@Test
	void 경로_변수_검증() {
		assertThat(rest.getForEntity("/members/0", String.class).getStatusCode().value()).isEqualTo(404);
	}

	@Test
	void 요청_파라미터_검증() {
		assertThat(rest.getForEntity("/members?size=500", String.class).getStatusCode().value()).isEqualTo(200);
	}

	@Test
	void age가_없는_등록_요청() {
		assertThat(post("{\"name\":\"홍길동\",\"email\":\"hong@example.com\"}")).isEqualTo(201);
	}

	@Test
	void age가_null인_등록_요청() {
		assertThat(post("{\"name\":\"홍길동\",\"email\":\"hong@example.com\",\"age\":null}")).isEqualTo(201);
	}
}
