package com.example.demo;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

// 6편 "Jackson 3의 기본값": 두 설정 가운데 하나를 쓰면 age 가 없는 요청이 다시 201로 등록된다.
class Jackson2DefaultsTest {

	static final String NO_AGE = """
			{"name":"홍길동","email":"hong@example.com"}""";

	@Nested
	@SpringBootTest(properties = "spring.jackson.deserialization.fail-on-null-for-primitives=false")
	@AutoConfigureMockMvc
	class 기본값_하나만_되돌림 {

		@Autowired
		MockMvcTester mvc;

		@Test
		void age를_0으로_등록한다() {
			assertThat(mvc.post().uri("/members").contentType(MediaType.APPLICATION_JSON).content(NO_AGE))
				.hasStatus(201).bodyJson().extractingPath("$.age").isEqualTo(0);
		}
	}

	@Nested
	@SpringBootTest(properties = "spring.jackson.use-jackson2-defaults=true")
	@AutoConfigureMockMvc
	class Jackson2_기본값 {

		@Autowired
		MockMvcTester mvc;

		@Test
		void age를_0으로_등록한다() {
			assertThat(mvc.post().uri("/members").contentType(MediaType.APPLICATION_JSON).content(NO_AGE))
				.hasStatus(201).bodyJson().extractingPath("$.age").isEqualTo(0);
		}
	}
}
