package com.example.props;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;

// 5편 "버전별 차이"의 Spring Boot 3.5.16 결과
class ConfigDiffTest {

	static ConfigurableApplicationContext run(String... args) {
		SpringApplication app = new SpringApplication(PropsApp.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		return app.run(args);
	}

	@Test
	void spring_profiles_키가_있으면_시작에_실패한다() {
		assertThatThrownBy(() -> run("--spring.config.location=classpath:/legacy-yaml/application.yml",
				"--spring.profiles.active=prod"))
			.hasMessageContaining("Property 'spring.profiles' imported from location 'class path resource [legacy-yaml/application.yml]' is invalid and should be replaced with 'spring.config.activate.on-profile'");
	}

	@Test
	void 허용하지_않는_문자가_있는_프로필_이름은_시작에_실패한다() {
		assertThatThrownBy(() -> run("--spring.profiles.active=prod#1"))
			.hasStackTraceContaining("Profile 'prod#1' must contain a letter, digit or allowed char ('-', '_', '.', '+', '@')");
	}

	@Test
	void 생성자가_하나면_ConstructorBinding_없이_생성자로_받는다() {
		try (ConfigurableApplicationContext context = run("--legacy.name=x")) {
			assertThat(context.getBean(ClassProperties.class).getName()).isEqualTo("x");
		}
	}
}
