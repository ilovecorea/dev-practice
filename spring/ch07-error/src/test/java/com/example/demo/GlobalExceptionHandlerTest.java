package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.client.RestTestClient;

// 7편 "예외 처리기 만들기": GlobalExceptionHandler 와 messages.properties 를 넣은 최종 상태
// 검증 메시지는 요청의 언어를 따르므로, 글(한국어 환경에서 실행)과 같게 Accept-Language: ko-KR 을 보낸다.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class GlobalExceptionHandlerTest {

	@Autowired
	RestTestClient client;

	@Test
	void 없는_회원은_404_ProblemDetail() {
		client.get().uri("/members/99").exchange()
			.expectStatus().isEqualTo(404)
			.expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
			.expectBody().json("""
					{"detail":"회원을 찾을 수 없습니다. id=99","status":404,"title":"회원 없음","type":"https://example.com/problems/member-not-found","memberId":99}""",
					JsonCompareMode.STRICT);
	}

	@Test
	void 요청_본문_검증_오류_목록() {
		client.post().uri("/members").header("Accept-Language", "ko-KR")
			.contentType(MediaType.APPLICATION_JSON)
			.body("""
					{"name":"","email":"bad","age":-1}""")
			.exchange()
			.expectStatus().isEqualTo(400)
			// 필드 오류의 순서는 실행할 때마다 달라질 수 있어 순서는 비교하지 않는다(LENIENT).
			.expectBody().json("""
					{"detail":"요청 본문의 입력값이 올바르지 않습니다.","status":400,"title":"입력값 오류","errors":[{"name":"name","message":"공백일 수 없습니다"},{"name":"email","message":"올바른 형식의 이메일 주소여야 합니다"},{"name":"age","message":"0 이상이어야 합니다"}]}""",
					JsonCompareMode.LENIENT);
	}

	@Test
	void 경로_변수_검증_오류_목록() {
		client.get().uri("/members/0").header("Accept-Language", "ko-KR").exchange()
			.expectStatus().isEqualTo(400)
			.expectBody().json("""
					{"detail":"요청 경로나 파라미터의 값이 올바르지 않습니다.","status":400,"title":"Bad Request","errors":[{"name":"id","message":"0보다 커야 합니다"}]}""",
					JsonCompareMode.STRICT);
	}
}
