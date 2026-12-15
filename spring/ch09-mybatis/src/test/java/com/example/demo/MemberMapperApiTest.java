package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 9편 "실행되는 SQL 확인", "동적 SQL", "#{}와 ${}의 차이": 회원 세 명을 등록하고 SQL 로그를 확인한다.
// 테스트 메서드는 순서대로 실행되고 같은 데이터베이스를 쓴다.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MemberMapperApiTest {

	@Autowired
	MockMvcTester mvc;

	@Test
	@Order(1)
	void 등록하면_id와_createdAt이_채워진_회원을_돌려준다(CapturedOutput output) {
		String[][] members = { { "홍길동", "hong@example.com", "30" }, { "김철수", "kim@example.com", "25" },
				{ "이영희", "lee@example.com", "41" } };
		for (int i = 0; i < members.length; i++) {
			String[] m = members[i];
			var result = assertThat(mvc.post().uri("/members").contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"%s\",\"email\":\"%s\",\"age\":%s}".formatted(m[0], m[1], m[2])))
				.hasStatus(201)
				.hasHeader("Location", "/members/" + (i + 1));
			result.bodyJson().extractingPath("$.id").isEqualTo(i + 1);
			// 글의 출력: "createdAt":"2026-12-09T20:55:31.220368" (마이크로초까지 있는 LocalDateTime)
			result.bodyJson().extractingPath("$.createdAt").asString()
				.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d+");
		}
		assertThat(output.getOut())
			.contains(": ==>  Preparing: insert into member (name, email, age) values (?, ?, ?)")
			.contains(": ==> Parameters: 홍길동(String), hong@example.com(String), 30(Integer)")
			.contains(": <==    Updates: 1")
			.contains(": ==>  Preparing: select id, name, email, age, created_at from member where id = ?")
			.contains(": ==> Parameters: 1(Long)")
			.contains(": <==      Total: 1");
	}

	@Test
	@Order(2)
	void 값이_있는_조건만_where에_들어간다(CapturedOutput output) {
		assertThat(mvc.get().uri("/members")).hasStatusOk().bodyJson().extractingPath("$.length()").isEqualTo(3);
		assertThat(mvc.get().uri("/members").param("minAge", "30")).hasStatusOk()
			.bodyJson().extractingPath("$[*].name").asArray().containsExactly("홍길동", "이영희");
		assertThat(mvc.get().uri("/members").param("name", "홍길동").param("minAge", "20")).hasStatusOk()
			.bodyJson().extractingPath("$[*].name").asArray().containsExactly("홍길동");

		assertThat(output.getOut())
			.contains("==>  Preparing: select id, name, email, age, created_at from member order by id")
			.contains("==>  Preparing: select id, name, email, age, created_at from member WHERE age >= ? order by id")
			.contains("==>  Preparing: select id, name, email, age, created_at from member WHERE name = ? and age >= ? order by id");
	}

	@Test
	@Order(3)
	void 달러_중괄호는_값을_SQL에_그대로_붙인다(CapturedOutput output) {
		// name=x' or '1'='1 을 넣으면 조건이 항상 참이 되어 모든 회원이 조회된다.
		assertThat(mvc.get().uri("/members/unsafe").param("name", "x' or '1'='1")).hasStatusOk()
			.bodyJson().extractingPath("$.length()").isEqualTo(3);
		assertThat(output.getOut())
			.contains("==>  Preparing: select id, name, email, age, created_at from member where name = 'x' or '1'='1'")
			.contains("==> Parameters: \n").as("파라미터가 없다");
	}

	@Test
	@Order(4)
	void 같은_이메일로_다시_등록하면_DuplicateKeyException() {
		assertThat(mvc.post().uri("/members").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"홍길동","email":"hong@example.com","age":30}"""))
			.hasFailed()
			.failure().hasCauseInstanceOf(org.springframework.dao.DuplicateKeyException.class);
	}
}
