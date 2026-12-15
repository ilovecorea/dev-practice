package com.example.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

// 6편: 서버를 무작위 포트로 띄우고 curl 과 같은 요청을 보낸다.
// 매핑되지 않은 URL과 검증 실패의 JSON 오류 본문은 /error 경로에서 만들어지므로 실제 서버로 확인한다.
// 회원 저장소가 컨트롤러의 Map 이라, 테스트마다 컨텍스트를 새로 만들어 id 가 1부터 시작하게 한다.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@DirtiesContext(classMode = ClassMode.BEFORE_EACH_TEST_METHOD)
@ExtendWith(OutputCaptureExtension.class)
class MemberApiTest {

	static final String HONG = """
			{"name":"홍길동","email":"hong@example.com","age":30}""";

	@Autowired
	RestTestClient client;

	@Test
	void 등록하면_201과_Location을_돌려준다() {
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON).body(HONG)
			.exchange()
			.expectStatus().isCreated()
			.expectHeader().location("/members/1")
			.expectHeader().contentType(MediaType.APPLICATION_JSON)
			.expectBody().json("""
					{"id":1,"name":"홍길동","email":"hong@example.com","age":30}""", org.springframework.test.json.JsonCompareMode.STRICT);
	}

	@Test
	void 표2의_상태_코드() {
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON).body(HONG).exchange()
			.expectStatus().isEqualTo(201);
		client.get().uri("/members/1").exchange().expectStatus().isEqualTo(200);
		// 등록되지 않은 회원: 본문 없는 404
		client.get().uri("/members/99").exchange().expectStatus().isEqualTo(404).expectBody().isEmpty();
		client.delete().uri("/members/1").exchange().expectStatus().isEqualTo(204);
	}

	@Test
	void 목록은_size만큼_돌려준다() {
		for (int i = 0; i < 3; i++) {
			client.post().uri("/members").contentType(MediaType.APPLICATION_JSON)
				.body("{\"name\":\"회원" + i + "\",\"email\":\"m" + i + "@example.com\",\"age\":20}")
				.exchange().expectStatus().isCreated();
		}
		client.get().uri("/members?size=2").exchange().expectStatus().isOk()
			.expectBody().jsonPath("$.length()").isEqualTo(2);
	}

	@Test
	void 매핑되지_않은_URL은_JSON_본문이_있는_404() {
		// URL 끝의 슬래시: 3.0부터 /members/ 는 /members 메서드에 매핑되지 않는다.
		client.get().uri("/members/").exchange()
			.expectStatus().isEqualTo(404)
			.expectBody()
			.jsonPath("$.status").isEqualTo(404)
			.jsonPath("$.error").isEqualTo("Not Found")
			.jsonPath("$.path").isEqualTo("/members/")
			.jsonPath("$.timestamp").exists();
	}

	@Test
	void 끝에_슬래시가_붙은_URL은_매핑되지_않는다() {
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON).body(HONG).exchange();
		client.get().uri("/members/1/").exchange().expectStatus().isEqualTo(404);
	}

	@Test
	void 요청_본문이_틀리면_400(CapturedOutput output) {
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON)
			.body("""
					{"name":"","email":"bad","age":-1}""")
			.exchange()
			.expectStatus().isEqualTo(400)
			.expectBody()
			.jsonPath("$.status").isEqualTo(400)
			.jsonPath("$.error").isEqualTo("Bad Request")
			.jsonPath("$.path").isEqualTo("/members")
			// 기본 오류 응답에는 검증 오류 내용이 없다.
			.jsonPath("$.errors").doesNotExist();
		// 서버 로그에는 WARN 으로 남는다.
		assertThat(output).contains("Resolved [org.springframework.web.bind.MethodArgumentNotValidException: Validation failed for argument [0]")
			.contains("with 3 errors");
	}

	@Test
	void 경로_변수와_요청_파라미터도_검증한다() {
		client.get().uri("/members/0").exchange().expectStatus().isEqualTo(400);
		client.get().uri("/members?size=500").exchange().expectStatus().isEqualTo(400);
	}

	@Test
	void age가_없거나_null이면_Jackson_3은_400(CapturedOutput output) {
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON)
			.body("""
					{"name":"홍길동","email":"hong@example.com"}""")
			.exchange().expectStatus().isEqualTo(400);
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON)
			.body("""
					{"name":"홍길동","email":"hong@example.com","age":null}""")
			.exchange().expectStatus().isEqualTo(400);
		assertThat(output).contains(
				"JSON parse error: Cannot map `null` into type `int` (set `DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES` to 'false' to allow)");
	}
}
