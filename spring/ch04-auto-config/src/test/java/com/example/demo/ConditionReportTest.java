package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import javax.sql.DataSource;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport.ConditionAndOutcomes;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

// 4편 "조건 평가 보고서"와 "자동 구성 제외": --debug 로 출력되는 보고서를 코드로 읽어 확인한다.
class ConditionReportTest {

	static Map<String, ConditionAndOutcomes> report(ConfigurableApplicationContext context) {
		return ConditionEvaluationReport.get(context.getBeanFactory()).getConditionAndOutcomesBySource();
	}

	// 조건 가운데 충족하지 못한 조건의 메시지
	static String failedMessage(ConditionAndOutcomes outcomes) {
		java.util.List<String> messages = new java.util.ArrayList<>();
		outcomes.forEach(o -> {
			if (!o.getOutcome().isMatch()) {
				messages.add(o.getOutcome().getMessage());
			}
		});
		return String.join("\n", messages);
	}

	static ConditionAndOutcomes find(ConfigurableApplicationContext context, String suffix) {
		return report(context).entrySet().stream()
			.filter(e -> e.getKey().endsWith(suffix))
			.map(Map.Entry::getValue)
			.findFirst().orElseThrow(() -> new AssertionError(suffix + " 가 보고서에 없습니다"));
	}

	@Nested
	@SpringBootTest
	class 기본_실행 {

		@Autowired
		ConfigurableApplicationContext context;

		@Test
		void JacksonAutoConfiguration은_적용되고_JMX는_적용되지_않는다() {
			// @SpringBootTest 는 spring.jmx.enabled=false 를 넣으므로, bootRun 과 같은 조건으로 보려고 직접 실행한다.
			SpringApplication app = new SpringApplication(DemoApplication.class);
			app.setWebApplicationType(WebApplicationType.NONE);
			try (ConfigurableApplicationContext plain = app.run()) {
				assertThat(find(plain, ".JacksonAutoConfiguration").isFullMatch()).isTrue();
				assertThat(find(plain, ".JacksonAutoConfiguration#jacksonJsonMapper").isFullMatch()).isTrue();
				ConditionAndOutcomes jmx = find(plain, ".JmxAutoConfiguration");
				assertThat(jmx.isFullMatch()).isFalse();
				assertThat(failedMessage(jmx))
					.contains("@ConditionalOnBooleanProperty (spring.jmx.enabled=true) did not find property 'spring.jmx.enabled'");
			}
		}

		@Test
		void Flyway_스타터가_있으면_마이그레이션이_실행된다() {
			// 시작 로그: Successfully applied 1 migration to schema "PUBLIC", now at version v1
			JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
			assertThat(jdbc.queryForObject(
					"select count(*) from \"flyway_schema_history\" where \"version\" = '1' and \"success\" = true", Integer.class))
				.isEqualTo(1);
		}
	}

	@Nested
	@SpringBootTest(properties = "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration")
	class 데이터소스_자동_구성_제외 {

		@Autowired
		ConfigurableApplicationContext context;

		@Test
		void 제외한_자동_구성과_Flyway가_함께_빠진다() {
			ConditionEvaluationReport report = ConditionEvaluationReport.get(context.getBeanFactory());
			assertThat(report.getExclusions())
				.containsExactly("org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration");
			assertThat(context.getBeanNamesForType(DataSource.class)).isEmpty();

			ConditionAndOutcomes flyway = find(context, ".FlywayAutoConfiguration");
			assertThat(flyway.isFullMatch()).isFalse();
			assertThat(failedMessage(flyway))
				.contains("did not find any beans of type javax.sql.DataSource");
		}
	}
}
