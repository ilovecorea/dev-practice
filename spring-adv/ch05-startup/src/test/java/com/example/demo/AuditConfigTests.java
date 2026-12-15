package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 「Spring AOT의 제약」 절. 실행할 때 준 속성으로 조건부 빈을 켜고 끌 수 있는지 확인한다.
 * 글처럼 앱을 별도 프로세스로 띄우고 시작 로그를 본다.
 */
class AuditConfigTests {

	static final String BEAN_CREATED = "감사 로그 빈을 만들었습니다";

	@Test
	void propertyCreatesBeanWithoutAot() throws Exception {
		// java -jar demo-0.0.1-SNAPSHOT.jar --audit.enabled=true
		try (AppProcess app = new AppProcess(List.of(), "--audit.enabled=true")) {
			assertThat(app.output()).contains(BEAN_CREATED);
		}
	}

	@Test
	void propertyIsIgnoredWithAot() throws Exception {
		// java -Dspring.aot.enabled=true -jar demo-0.0.1-SNAPSHOT.jar --audit.enabled=true
		try (AppProcess app = new AppProcess(List.of("-Dspring.aot.enabled=true"), "--audit.enabled=true")) {
			assertThat(app.output()).contains("Starting AOT-processed DemoApplication").doesNotContain(BEAN_CREATED);
		}
	}

	@Test
	void generatedCodeHasNoAuditLoggerDefinition() throws Exception {
		// 빌드할 때 audit.enabled 가 없었으므로, 생성된 코드에는 auditConfig 의 정의만 있다.
		Class<?> generated = Class.forName("com.example.demo.web.AuditConfig__BeanDefinitions");
		List<String> methods = Arrays.stream(generated.getDeclaredMethods()).map(Method::getName).toList();
		assertThat(methods).contains("getAuditConfigBeanDefinition").doesNotContain("getAuditLoggerBeanDefinition");
	}

}
