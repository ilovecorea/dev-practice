package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 4편 "자동 구성 바꾸기"와 "속성 변경": @WebMvcTest 는 JsonConfig(일반 @Configuration)를 가져오지 않으므로
// 아무것도 바꾸지 않은 자동 구성의 동작을 확인할 수 있다.
class HelloDefaultJsonTest {

	@Nested
	@WebMvcTest(HelloController.class)
	class 기본값 {

		@Autowired
		MockMvcTester mvc;

		@Test
		void 응답이_한_줄로_출력된다() {
			assertThat(mvc.get().uri("/hello"))
				.hasBodyTextEqualTo("{\"message\":\"Hello, Spring Boot\",\"count\":1}");
		}
	}

	@Nested
	@WebMvcTest(HelloController.class)
	@TestPropertySource(properties = "spring.jackson.serialization.indent-output=true")
	class 속성_변경 {

		@Autowired
		MockMvcTester mvc;

		@Test
		void indent_output을_켜면_들여쓰기된다() {
			assertThat(mvc.get().uri("/hello"))
				.hasBodyTextEqualTo("""
						{
						  "message" : "Hello, Spring Boot",
						  "count" : 1
						}""");
		}
	}
}
