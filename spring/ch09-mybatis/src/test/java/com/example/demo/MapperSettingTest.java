package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 9편 "매퍼 XML"과 "열 이름과 필드 이름": 설정을 빼면 어떻게 되는지 확인한다.
class MapperSettingTest {

	static final String HONG = """
			{"name":"홍길동","email":"hong@example.com","age":30}""";

	@Nested
	@SpringBootTest(properties = "mybatis.configuration.map-underscore-to-camel-case=false")
	@AutoConfigureMockMvc
	@Import(TestcontainersConfiguration.class)
	class 밑줄_변환_끔 {

		@Autowired
		MockMvcTester mvc;

		@Test
		void created_at이_createdAt에_들어가지_않는다() {
			assertThat(mvc.post().uri("/members").contentType(MediaType.APPLICATION_JSON).content(HONG))
				.hasStatus(201)
				.bodyJson().isEqualTo("""
						{"id":1,"name":"홍길동","email":"hong@example.com","age":30,"createdAt":null}""");
		}
	}

	@Nested
	@SpringBootTest(properties = "mybatis.mapper-locations=classpath:no-mapper/*.xml")
	@AutoConfigureMockMvc
	@Import(TestcontainersConfiguration.class)
	class 매퍼_XML_위치가_틀림 {

		@Autowired
		MockMvcTester mvc;

		@Test
		void Invalid_bound_statement() {
			assertThat(mvc.get().uri("/members/1"))
				.hasFailed()
				.failure().rootCause()
				.hasMessage("Invalid bound statement (not found): com.example.demo.MemberMapper.findById");
		}
	}
}
