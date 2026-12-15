package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

// 10편 "커넥션 풀 크기": 커넥션이 1개뿐이면 REQUIRES_NEW 가 둘째 커넥션을 받지 못해 3초 뒤 실패한다.
@SpringBootTest(properties = { "spring.datasource.hikari.maximum-pool-size=1",
		"spring.datasource.hikari.connection-timeout=3000" })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PoolSizeTest {

	@Autowired
	MockMvcTester mvc;

	@Test
	void REQUIRES_NEW는_커넥션을_받지_못한다() {
		assertThat(mvc.post().uri("/tx/reset")).hasStatusOk();
		assertThat(mvc.post().uri("/tx/requires-new").param("fail", "false"))
			.bodyJson().isEqualTo("""
					{"result":"CannotCreateTransactionException: Could not open JDBC Connection for transaction","audit":0,"member":0}""",
					JsonCompareMode.STRICT);
	}

	@Test
	void REQUIRED는_커넥션_하나로_처리한다() {
		assertThat(mvc.post().uri("/tx/reset")).hasStatusOk();
		assertThat(mvc.post().uri("/tx/required").param("fail", "false"))
			.bodyJson().isEqualTo("""
					{"result":"ok","audit":1,"member":1}""", JsonCompareMode.STRICT);
	}
}
