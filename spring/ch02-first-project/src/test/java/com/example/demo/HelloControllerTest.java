package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

// 2편: 내장 Tomcat을 무작위 포트로 띄우고 curl -i 와 같은 요청을 보낸다.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class HelloControllerTest {

	@Autowired
	RestTestClient client;

	@Test
	void hello는_200과_문자열을_돌려준다() {
		client.get().uri("/hello")
			.exchange()
			.expectStatus().isEqualTo(HttpStatus.OK)
			// 글의 응답 헤더: Content-Type: text/plain;charset=UTF-8, Content-Length: 18
			.expectHeader().contentType(new MediaType(MediaType.TEXT_PLAIN, java.nio.charset.StandardCharsets.UTF_8))
			.expectHeader().contentLength(18)
			.expectBody(String.class).isEqualTo("Hello, Spring Boot");
	}

	@Test
	void 내장_서버는_Tomcat_11이다() {
		// 시작 로그의 "Starting Servlet engine: [Apache Tomcat/11.0.27]" 과 같은 값이다.
		assertThat(org.apache.catalina.util.ServerInfo.getServerNumber()).startsWith("11.0.27");
	}
}
