package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 12편 "목 객체 누락 오류": 일부러 실패하는 테스트라 빌드에 넣지 않았다.
// 직접 확인하려면 이 파일을 src/test/java/com/example/demo/ 로 복사하고 실행한다.
//   ./gradlew :ch12-test:test --tests NoMockTest
// @MockitoBean MemberMapper 필드가 없어, MemberController 를 만들 때 MemberMapper 빈을 찾지 못한다.
//   Caused by: org.springframework.beans.factory.NoSuchBeanDefinitionException:
//     No qualifying bean of type 'com.example.demo.MemberMapper' available
@WebMvcTest(MemberController.class)
class NoMockTest {

	@Autowired
	MockMvcTester mvc;

	@Test
	void 컨텍스트를_만들지_못한다() {
		assertThat(mvc.get().uri("/members/1")).hasStatusOk();
	}
}
