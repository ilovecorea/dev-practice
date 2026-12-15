package com.example.props;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

// 5편 "버전별 차이"의 Spring Boot 2.7.18 결과
@ExtendWith(OutputCaptureExtension.class)
class ConfigDiffTest {

	static ConfigurableApplicationContext run(String... args) {
		return run(PropsApp.class, args);
	}

	static ConfigurableApplicationContext run(Class<?> source, String... args) {
		SpringApplication app = new SpringApplication(source);
		app.setWebApplicationType(WebApplicationType.NONE);
		return app.run(args);
	}

	@Test
	void spring_profiles_키는_경고만_내고_적용된다(CapturedOutput output) {
		try (ConfigurableApplicationContext context = run(PlainApp.class, "--spring.config.location=classpath:/legacy-yaml/application.yml",
				"--spring.profiles.active=prod")) {
			assertThat(context.getEnvironment().getProperty("app.greeting")).isEqualTo("운영 인사말");
		}
		assertThat(output).contains("Property 'spring.profiles' imported from location 'class path resource [legacy-yaml/application.yml]' is invalid and should be replaced with 'spring.config.activate.on-profile'");
	}

	@Test
	void 프로필_이름_검사가_없다() {
		try (ConfigurableApplicationContext context = run(PlainApp.class, "--spring.profiles.active=prod#1")) {
			assertThat(context.getEnvironment().getActiveProfiles()).containsExactly("prod#1");
		}
	}

	@Test
	void ConstructorBinding이_없으면_시작에_실패한다(CapturedOutput output) {
		assertThatThrownBy(() -> run("--legacy.name=x")).isInstanceOf(Exception.class);
		assertThat(output).contains("Parameter 0 of constructor in com.example.props.ClassProperties required a bean of type 'java.lang.String' that could not be found.");
	}
}
