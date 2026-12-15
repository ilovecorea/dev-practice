package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 3편 "의존성 주입하기": curl "http://localhost:8080/orders?item=book" 과 같은 요청.
@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

	@Autowired
	MockMvcTester mvc;

	@Test
	void Primary가_붙은_EmailSender가_주입된다() {
		// 글의 출력: email: book ordered on 2026-12-09 (날짜는 실행한 날)
		String today = LocalDate.now(ZoneId.of("Asia/Seoul")).toString();
		assertThat(mvc.get().uri("/orders").param("item", "book"))
			.hasStatusOk()
			.hasBodyTextEqualTo("email: book ordered on " + today);
	}
}
