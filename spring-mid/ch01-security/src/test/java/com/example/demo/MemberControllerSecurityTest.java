package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// @WebMvcTest 는 개발자가 만든 @Configuration 을 등록하지 않으므로 보안 설정을 @Import 로 가져온다.
// @WithMockUser 는 DB 에서 사용자를 찾지 않으므로 이 테스트에는 PostgreSQL 이 필요 없다.
@WebMvcTest(MemberController.class)
@Import({ SecurityConfig.class, ProblemDetailSecurityHandler.class })
class MemberControllerSecurityTest {

	@Autowired
	MockMvcTester mvc;

	@Test
	void 로그인하지_않으면_401() {
		assertThat(mvc.get().uri("/api/members")).hasStatus(401);
	}

	@Test
	@WithMockUser(roles = "USER")
	void 일반_사용자는_목록을_조회한다() {
		assertThat(mvc.get().uri("/api/members")).hasStatusOk();
	}

	@Test
	@WithMockUser(roles = "USER")
	void 일반_사용자는_등록할_수_없다() {
		assertThat(mvc.post().uri("/api/members")).hasStatus(403);
	}

	@Test
	@WithMockUser(roles = "USER")
	void 일반_사용자는_삭제할_수_없다() {
		assertThat(mvc.delete().uri("/api/members/1")).hasStatus(403);
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void 관리자는_삭제한다() {
		assertThat(mvc.delete().uri("/api/members/1")).hasStatus(204);
	}
}
