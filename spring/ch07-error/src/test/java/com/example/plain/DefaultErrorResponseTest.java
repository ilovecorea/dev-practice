package com.example.plain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.client.RestTestClient;

// 7편 "기본 오류 응답", "오류 메시지 포함 설정", "ProblemDetail 응답 켜기", "type과 instance 필드"
// 예외 처리기가 없는 PlainApp 을 무작위 포트로 띄우고 요청한다.
class DefaultErrorResponseTest {

	static final String INVALID = """
			{"name":"","email":"bad","age":-1}""";

	@Nested
	@SpringBootTest(classes = PlainApp.class, webEnvironment = WebEnvironment.RANDOM_PORT)
	@AutoConfigureRestTestClient
	class 기본값 {

		@Autowired
		RestTestClient client;

		@Test
		void 처리기가_없는_업무_예외는_500() {
			client.get().uri("/members/99").exchange()
				.expectStatus().isEqualTo(500)
				.expectHeader().contentType(MediaType.APPLICATION_JSON)
				.expectBody()
				.jsonPath("$.status").isEqualTo(500)
				.jsonPath("$.error").isEqualTo("Internal Server Error")
				.jsonPath("$.path").isEqualTo("/members/99")
				.jsonPath("$.timestamp").exists()
				// 기본 오류 응답에는 예외 메시지가 들어가지 않는다.
				.jsonPath("$.message").doesNotExist();
		}
	}

	@Nested
	@SpringBootTest(classes = PlainApp.class, webEnvironment = WebEnvironment.RANDOM_PORT,
			properties = { "spring.web.error.include-message=always", "spring.web.error.include-binding-errors=always" })
	@AutoConfigureRestTestClient
	class 메시지_포함 {

		@Autowired
		RestTestClient client;

		@Test
		void message_필드가_들어간다() {
			client.get().uri("/members/99").exchange()
				.expectStatus().isEqualTo(500)
				.expectBody().jsonPath("$.message").isEqualTo("회원을 찾을 수 없습니다. id=99");
		}
	}

	@Nested
	@SpringBootTest(classes = PlainApp.class, webEnvironment = WebEnvironment.RANDOM_PORT,
			properties = "server.error.include-message=always")
	@AutoConfigureRestTestClient
	class 이전_속성_이름 {

		@Autowired
		RestTestClient client;

		@Test
		void server_error_속성은_오류_없이_무시된다() {
			client.get().uri("/members/99").exchange()
				.expectStatus().isEqualTo(500)
				.expectBody().jsonPath("$.message").doesNotExist();
		}
	}

	@Nested
	@SpringBootTest(classes = PlainApp.class, webEnvironment = WebEnvironment.RANDOM_PORT,
			// 메시지 파일을 쓰기 전 단계라 messages.properties 를 읽지 않게 한다.
			properties = { "spring.mvc.problemdetails.enabled=true", "spring.messages.basename=no-messages" })
	@AutoConfigureRestTestClient
	class ProblemDetail_켜기 {

		@Autowired
		RestTestClient client;

		@Test
		void Spring_MVC_자체_예외가_ProblemDetail로_바뀐다() {
			client.post().uri("/members").contentType(MediaType.APPLICATION_JSON).body(INVALID).exchange()
				.expectStatus().isEqualTo(400)
				.expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
				.expectBody().json("""
						{"detail":"Invalid request content.","status":400,"title":"Bad Request"}""",
						JsonCompareMode.STRICT);
		}

		@Test
		void 값을_정하지_않은_type과_instance는_나오지_않는다() {
			client.get().uri("/nothing").exchange()
				.expectStatus().isEqualTo(404)
				.expectBody().json("""
						{"detail":"No static resource nothing.","status":404,"title":"Not Found"}""",
						JsonCompareMode.STRICT);
		}

		@Test
		void 업무_예외는_ProblemDetail로_바뀌지_않는다() {
			client.get().uri("/members/99").exchange()
				.expectStatus().isEqualTo(500)
				.expectBody().jsonPath("$.error").isEqualTo("Internal Server Error");
		}
	}

	@Nested
	@SpringBootTest(classes = PlainApp.class, webEnvironment = WebEnvironment.RANDOM_PORT,
			properties = "spring.mvc.problemdetails.enabled=true")
	@AutoConfigureRestTestClient
	class 메시지_파일 {

		@Autowired
		RestTestClient client;

		@Test
		void 요청_본문_검증_예외의_문구가_바뀐다() {
			client.post().uri("/members").contentType(MediaType.APPLICATION_JSON).body(INVALID).exchange()
				.expectStatus().isEqualTo(400)
				.expectBody()
				.jsonPath("$.title").isEqualTo("입력값 오류")
				.jsonPath("$.detail").isEqualTo("요청 본문의 입력값이 올바르지 않습니다.");
		}

		@Test
		void 경로_변수_검증_예외의_detail은_바뀌지_않는다() {
			// 글: 4.2.0 에서는 메시지 파일에 적어도 원래 문구 "Validation failure" 가 나왔다.
			client.get().uri("/members/0").exchange()
				.expectStatus().isEqualTo(400)
				.expectBody().jsonPath("$.detail").isEqualTo("Validation failure");
		}
	}
}
