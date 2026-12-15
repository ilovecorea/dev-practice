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
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 8편 "실행되는 SQL 확인"과 "저장과 조회": ddl-auto=create, show-sql=true 로 실행한 결과
// 테스트 메서드는 순서대로 실행되고 같은 데이터베이스를 쓴다.
@SpringBootTest(properties = { "spring.jpa.hibernate.ddl-auto=create", "spring.jpa.show-sql=true" })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MemberApiTest {

	@Autowired
	MockMvcTester mvc;

	private void create(String json, String expected) {
		assertThat(mvc.post().uri("/members").contentType(MediaType.APPLICATION_JSON).content(json))
			.hasStatus(201)
			.bodyJson().isEqualTo(expected, JsonCompareMode.STRICT);
	}

	@Test
	@Order(1)
	void 회원_세_명을_등록하고_조회한다(CapturedOutput output) {
		create("""
				{"name":"홍길동","email":"hong@example.com","age":30}""", """
				{"id":1,"name":"홍길동","email":"hong@example.com","age":30}""");
		create("""
				{"name":"김철수","email":"kim@example.com","age":25}""", """
				{"id":2,"name":"김철수","email":"kim@example.com","age":25}""");
		create("""
				{"name":"이영희","email":"lee@example.com","age":41}""", """
				{"id":3,"name":"이영희","email":"lee@example.com","age":41}""");

		assertThat(mvc.get().uri("/members").param("minAge", "30"))
			.hasStatusOk()
			.hasBodyTextEqualTo("""
					[{"id":3,"name":"이영희","email":"lee@example.com","age":41},{"id":1,"name":"홍길동","email":"hong@example.com","age":30}]""");
		assertThat(mvc.get().uri("/members/by-email").param("email", "kim@example.com"))
			.hasStatusOk()
			.hasBodyTextEqualTo("""
					{"id":2,"name":"김철수","email":"kim@example.com","age":25}""");

		// show-sql 로 출력된 SQL
		assertThat(output.getOut())
			.contains("Hibernate: select nextval('member_seq')")
			.contains("Hibernate: insert into member (age,email,name,id) values (?,?,?,?)")
			.contains("Hibernate: select m1_0.id,m1_0.age,m1_0.email,m1_0.name from member m1_0 where m1_0.age>=? order by m1_0.age desc")
			.contains("Hibernate: select m1_0.id,m1_0.age,m1_0.email,m1_0.name from member m1_0 where m1_0.email=?");
	}

	@Test
	@Order(2)
	void 없는_회원은_404() {
		assertThat(mvc.get().uri("/members/999")).hasStatus(404)
			.bodyJson().extractingPath("$.memberId").isEqualTo(999);
	}

	@Test
	@Order(3)
	void 같은_이메일로_다시_등록하면_500() {
		// PostgreSQL 이 유니크 제약을 어긴 insert 를 거부하고, Spring 이 DataIntegrityViolationException 으로 바꿔 던진다.
		// 처리기가 없는 예외라 서버에서는 500 이 된다. MockMvc 는 /error 로 넘기지 않으므로 예외가 그대로 나온다.
		assertThat(mvc.post().uri("/members").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"홍길동","email":"hong@example.com","age":30}"""))
			.hasFailed()
			.failure().hasCauseInstanceOf(org.springframework.dao.DataIntegrityViolationException.class)
			.hasMessageContaining("member_email_key");
	}
}
