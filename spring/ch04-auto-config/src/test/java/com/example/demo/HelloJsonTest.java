package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 4편 "커스터마이저 빈 등록": JsonConfig 의 커스터마이저가 적용되어 응답이 들여쓰기된다.
@SpringBootTest
@AutoConfigureMockMvc
class HelloJsonTest {

	@Autowired
	MockMvcTester mvc;

	@Test
	void 커스터마이저를_등록하면_응답이_들여쓰기된다() {
		assertThat(mvc.get().uri("/hello"))
			.hasStatusOk()
			.hasBodyTextEqualTo("""
					{
					  "message" : "Hello, Spring Boot",
					  "count" : 1
					}""");
	}
}
