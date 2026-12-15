// 12편 "컨트롤러 슬라이스 테스트": 웹 계층 빈만 띄우고 MemberMapper 는 목 객체로 바꾼다.
// 컨테이너를 띄우지 않는다.
package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(MemberController.class)
class MemberControllerTest {

	@Autowired
	MockMvcTester mvc;

	@MockitoBean
	MemberMapper memberMapper;

	@Test
	void 회원을_등록하면_201과_Location을_돌려준다() {
		Member saved = new Member("홍길동", "hong@example.com", 30);
		saved.setId(1L);
		saved.setCreatedAt(LocalDateTime.of(2026, 12, 13, 10, 0));
		given(memberMapper.insert(any())).willAnswer(invocation -> {
			invocation.<Member>getArgument(0).setId(1L);
			return 1;
		});
		given(memberMapper.findById(1L)).willReturn(Optional.of(saved));

		assertThat(mvc.post().uri("/members")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"홍길동","email":"hong@example.com","age":30}
						"""))
			.hasStatus(HttpStatus.CREATED)
			.hasHeader("Location", "/members/1")
			.bodyJson().extractingPath("$.name").isEqualTo("홍길동");
	}

	@Test
	void 입력값이_틀리면_400을_돌려주고_저장하지_않는다() {
		assertThat(mvc.post().uri("/members")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"","email":"hong","age":-1}
						"""))
			.hasStatus(HttpStatus.BAD_REQUEST);

		then(memberMapper).should(never()).insert(any());
	}

	@Test
	void 없는_회원을_조회하면_404를_돌려준다() {
		given(memberMapper.findById(99L)).willReturn(Optional.empty());

		assertThat(mvc.get().uri("/members/99"))
			.hasStatus(HttpStatus.NOT_FOUND)
			.bodyJson().extractingPath("$.memberId").isEqualTo(99);
	}
}
