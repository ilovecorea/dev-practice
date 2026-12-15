// 12편 "RestTestClient": 애플리케이션 전체를 무작위 포트로 띄우고 HTTP 로 요청한다.
// 서버 쪽 트랜잭션은 롤백되지 않으므로 두 테스트의 이메일을 다르게 적었다.
package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class MemberApiTest {

	@Autowired
	RestTestClient client;

	@Test
	void 등록한_회원을_다시_조회할_수_있다() {
		String location = client.post().uri("/members")
			.contentType(MediaType.APPLICATION_JSON)
			.body("""
					{"name":"홍길동","email":"hong@example.com","age":30}
					""")
			.exchange()
			.expectStatus().isCreated()
			.returnResult(String.class)
			.getResponseHeaders().getLocation().toString();

		client.get().uri(location)
			.exchange()
			.expectStatus().isOk()
			.expectBody().jsonPath("$.email").isEqualTo("hong@example.com");
	}

	@Test
	void 같은_이메일로_두_번_등록하면_두_번째는_실패한다() {
		String body = """
				{"name":"김철수","email":"kim@example.com","age":25}
				""";
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON).body(body)
			.exchange().expectStatus().isCreated();
		client.post().uri("/members").contentType(MediaType.APPLICATION_JSON).body(body)
			.exchange().expectStatus().is5xxServerError();
	}
}
