package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

// 원고의 "요청별 결과"와 "접두어 없는 비밀번호" 절을 실제 서버와 PostgreSQL 로 확인한다.
// 앱을 무작위 포트로 띄우고, curl 대신 Java HttpClient 로 요청을 보낸다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class JdbcUserIntegrationTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

	@LocalServerPort
	int port;

	@Autowired
	JdbcTemplate jdbcTemplate;

	final HttpClient http = HttpClient.newHttpClient();

	HttpResponse<String> send(String method, String path, String user, String password) throws Exception {
		HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
			.method(method, HttpRequest.BodyPublishers.noBody());
		if (user != null) {
			String token = Base64.getEncoder()
				.encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
			builder.header("Authorization", "Basic " + token);
		}
		return http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
	}

	@Test
	void 공지는_누구나_조회한다() throws Exception {
		var response = send("GET", "/api/public/notice", null, null);
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).isEqualTo("{\"notice\":\"점검 공지 없음\"}");
	}

	@Test
	void 인증_정보가_없거나_틀리면_401과_ProblemDetail() throws Exception {
		for (var response : new HttpResponse<?>[] { send("GET", "/api/members", null, null),
				send("GET", "/api/members", "hong", "wrong") }) {
			assertThat(response.statusCode()).isEqualTo(401);
			assertThat(response.headers().firstValue("WWW-Authenticate")).hasValue("Basic realm=\"member\"");
			assertThat(response.body().toString()).contains("\"title\":\"인증 필요\"", "\"status\":401");
		}
	}

	@Test
	void 일반_사용자는_조회만_하고_관리자는_등록한다() throws Exception {
		assertThat(send("GET", "/api/members", "hong", "hong1234").body()).isEqualTo("[\"홍길동\",\"김철수\"]");
		var denied = send("POST", "/api/members", "hong", "hong1234");
		assertThat(denied.statusCode()).isEqualTo(403);
		assertThat(denied.body()).contains("\"title\":\"권한 없음\"");
		assertThat(send("POST", "/api/members", "admin", "admin1234").statusCode()).isEqualTo(201);
		// 어느 규칙에도 맞지 않는 주소는 denyAll() 로 거부된다.
		assertThat(send("GET", "/other", "hong", "hong1234").statusCode()).isEqualTo(403);
	}

	@Test
	void 삭제는_PreAuthorize_로_관리자만_한다() throws Exception {
		assertThat(send("DELETE", "/api/members/1", "hong", "hong1234").statusCode()).isEqualTo(403);
		assertThat(send("DELETE", "/api/members/1", "admin", "admin1234").statusCode()).isEqualTo(204);
		assertThat(send("GET", "/api/me", "hong", "hong1234").body())
			.contains("\"authorities\":\"[ROLE_USER]\"", "\"username\":\"hong\"");
	}

	@Test
	void 비밀번호는_bcrypt_접두어를_붙여_저장한다() {
		String stored = jdbcTemplate.queryForObject("select password from users where username = 'hong'", String.class);
		assertThat(stored).startsWith("{bcrypt}$2a$10$");
	}

	@Test
	void 접두어가_없는_비밀번호는_로그인에_실패하고_noop을_붙이면_성공한다() throws Exception {
		jdbcTemplate.update("insert into users values ('legacy', 'legacy1234', true) on conflict do nothing");
		jdbcTemplate.update("insert into authorities values ('legacy', 'ROLE_USER') on conflict do nothing");
		// DelegatingPasswordEncoder 가 비교 방식을 고르지 못해 IllegalArgumentException 이 나고 401 이 돌아온다.
		assertThat(send("GET", "/api/members", "legacy", "legacy1234").statusCode()).isEqualTo(401);

		jdbcTemplate.update("update users set password = '{noop}legacy1234' where username = 'legacy'");
		assertThat(send("GET", "/api/members", "legacy", "legacy1234").statusCode()).isEqualTo(200);
	}
}
