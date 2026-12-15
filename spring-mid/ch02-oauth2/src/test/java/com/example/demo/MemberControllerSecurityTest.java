package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 클라이언트 등록이 시작할 때 인증 서버에 접속하므로 KeycloakTestSupport 의 컨테이너를 함께 쓴다.
// jwt() 는 토큰 검증을 건너뛰고 지정한 권한의 사용자로, oidcLogin() 은 로그인한 OIDC 사용자로 요청한다.
@WebMvcTest(MemberController.class)
@Import(SecurityConfig.class)
class MemberControllerSecurityTest extends KeycloakTestSupport {

	@Autowired
	MockMvcTester mvc;

	@Test
	void 토큰이_없으면_401() {
		assertThat(mvc.get().uri("/api/members")).hasStatus(401);
	}

	@Test
	void USER_역할의_토큰은_목록을_조회한다() {
		assertThat(mvc.get().uri("/api/members")
			.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
			.hasStatusOk();
	}

	@Test
	void USER_역할의_토큰은_관리_API에_403() {
		assertThat(mvc.get().uri("/api/admin/stats")
			.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
			.hasStatus(403);
	}

	@Test
	void 역할_변환기는_realm_access를_읽는다() {
		assertThat(mvc.get().uri("/api/admin/stats")
			.with(jwt()
				.jwt((token) -> token.claim("realm_access", Map.of("roles", List.of("ADMIN"))))
				.authorities(SecurityConfig::realmRoles)))
			.hasStatusOk();
	}

	@Test
	void 로그인한_사용자는_내_정보를_본다() {
		assertThat(mvc.get().uri("/me")
			.with(oidcLogin().idToken((token) -> token
				.claim("preferred_username", "hong")
				.claim("email", "hong@example.com"))))
			.hasStatusOk()
			.bodyJson().extractingPath("$.name").isEqualTo("hong");
	}

	@Test
	void 로그인하지_않으면_로그인으로_이동한다() {
		assertThat(mvc.get().uri("/me")).hasStatus(302)
			.hasHeader("Location", "/oauth2/authorization/keycloak");
	}
}
