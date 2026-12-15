package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;

// 7편 "type과 instance 필드": 3.5.16 은 값을 정하지 않은 type 에 about:blank, instance 에 요청 경로를 넣는다.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "spring.mvc.problemdetails.enabled=true")
class ErrorDiffTest {

	@Autowired
	TestRestTemplate rest;

	@Test
	void ProblemDetail에_type과_instance가_나온다() {
		String body = rest.getForEntity("/nothing", String.class).getBody();
		assertThat(body).isEqualTo(
				"{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,\"detail\":\"No static resource nothing.\",\"instance\":\"/nothing\"}");
	}
}
