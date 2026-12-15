package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import tools.jackson.databind.json.JsonMapper;

// 원고의 "토큰 확인", "토큰에 따른 응답", "로그인 흐름 확인" 절을 실제 Keycloak 으로 확인한다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class KeycloakIntegrationTest extends KeycloakTestSupport {

	@LocalServerPort
	int port;

	// 리다이렉트를 따라가지 않아야 302 응답과 Location 헤더를 볼 수 있다.
	final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();

	// 클라이언트 자격 증명 방식으로 member-batch 의 토큰을 받는다. 비밀 값은 realm 설정 파일의 실습용 값이다.
	String token() throws Exception {
		String form = "grant_type=client_credentials&client_id=member-batch&client_secret="
				+ URLEncoder.encode("member-batch-secret", StandardCharsets.UTF_8);
		HttpRequest request = HttpRequest.newBuilder(URI.create(issuer() + "/protocol/openid-connect/token"))
			.header("Content-Type", "application/x-www-form-urlencoded")
			.POST(HttpRequest.BodyPublishers.ofString(form))
			.build();
		String body = http.send(request, HttpResponse.BodyHandlers.ofString()).body();
		return JsonMapper.builder().build().readTree(body).get("access_token").asString();
	}

	HttpResponse<String> get(String path, String token) throws Exception {
		HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
		if (token != null) {
			builder.header("Authorization", "Bearer " + token);
		}
		return http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
	}

	@Test
	void 토큰이_없으면_401() throws Exception {
		var response = get("/api/members", null);
		assertThat(response.statusCode()).isEqualTo(401);
		assertThat(response.headers().firstValue("WWW-Authenticate").orElseThrow()).startsWith("Bearer");
	}

	@Test
	void USER_역할의_토큰은_목록을_조회하고_관리_API에는_403() throws Exception {
		String token = token();

		var members = get("/api/members", token);
		assertThat(members.statusCode()).isEqualTo(200);
		assertThat(members.body()).contains("\"caller\":\"service-account-member-batch\"", "ROLE_USER");

		var stats = get("/api/admin/stats", token);
		assertThat(stats.statusCode()).isEqualTo(403);
		assertThat(stats.headers().firstValue("WWW-Authenticate").orElseThrow())
			.contains("error=\"insufficient_scope\"");
	}

	@Test
	void 서명이_틀린_토큰은_401_invalid_token() throws Exception {
		var response = get("/api/members", token() + "x");
		assertThat(response.statusCode()).isEqualTo(401);
		assertThat(response.headers().firstValue("WWW-Authenticate").orElseThrow())
			.contains("error=\"invalid_token\"", "Invalid signature");
	}

	@Test
	void 로그인_요청에는_PKCE_값이_붙는다() throws Exception {
		var me = get("/me", null);
		assertThat(me.statusCode()).isEqualTo(302);
		assertThat(me.headers().firstValue("Location").orElseThrow()).endsWith("/oauth2/authorization/keycloak");

		var authorization = get("/oauth2/authorization/keycloak", null);
		assertThat(authorization.statusCode()).isEqualTo(302);
		assertThat(authorization.headers().firstValue("Location").orElseThrow())
			.startsWith(issuer() + "/protocol/openid-connect/auth?response_type=code")
			.contains("client_id=member-web", "code_challenge=", "code_challenge_method=S256");
	}
}
