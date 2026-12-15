package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport.ConditionAndOutcome;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

// 4편 "빈 직접 정의": 개발자가 JsonMapper 빈을 등록하면 자동 구성의 빈은 등록되지 않고,
// spring.jackson.* 속성과 커스터마이저도 적용되지 않는다.
@SpringBootTest(properties = "spring.jackson.serialization.indent-output=true")
@AutoConfigureMockMvc
@Import(DirectJsonMapperTest.JsonMapperConfig.class)
class DirectJsonMapperTest {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	ConfigurableApplicationContext context;

	@Test
	void indent_output을_넣어도_한_줄로_출력된다() {
		assertThat(mvc.get().uri("/hello"))
			.hasBodyTextEqualTo("{\"message\":\"Hello, Spring Boot\",\"count\":1}");
	}

	@Test
	void 조건_평가_보고서에서_jacksonJsonMapper가_빠진다() {
		ConditionEvaluationReport report = ConditionEvaluationReport.get(context.getBeanFactory());
		String key = report.getConditionAndOutcomesBySource().keySet().stream()
			.filter(name -> name.endsWith("JacksonAutoConfiguration#jacksonJsonMapper"))
			.findFirst().orElseThrow();
		ConditionAndOutcome outcome = report.getConditionAndOutcomesBySource().get(key).iterator().next();
		assertThat(outcome.getOutcome().isMatch()).isFalse();
		assertThat(outcome.getOutcome().getMessage())
			.contains("@ConditionalOnMissingBean (types: tools.jackson.databind.json.JsonMapper; SearchStrategy: all) found beans of type 'tools.jackson.databind.json.JsonMapper' jsonMapper");
	}

	@TestConfiguration
	static class JsonMapperConfig {

		@Bean
		public JsonMapper jsonMapper() {
			return JsonMapper.builder().build();
		}
	}
}
