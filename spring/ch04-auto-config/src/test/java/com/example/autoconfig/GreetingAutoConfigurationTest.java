package com.example.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.DemoApplication;

// 4편 "자동 구성 만들기"의 표 3: 조건에 따른 GreetingAutoConfiguration 의 동작
@ExtendWith(OutputCaptureExtension.class)
class GreetingAutoConfigurationTest {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(GreetingAutoConfiguration.class));

	@Test
	void 목록_파일에_자동_구성_클래스가_적혀_있다() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
			.contains("com.example.autoconfig.GreetingAutoConfiguration");
	}

	@Test
	void 기본() {
		runner.run(context -> assertThat(context.getBean(GreetingService.class).greet("Spring")).isEqualTo("Hello, Spring"));
	}

	@Test
	void 속성_끔() {
		runner.withPropertyValues("greeting.enabled=false")
			.run(context -> assertThat(context).doesNotHaveBean(GreetingService.class));
	}

	@Test
	void 빈_등록() {
		runner.withUserConfiguration(MyGreetingConfig.class)
			.run(context -> assertThat(context.getBean(GreetingService.class).greet("Spring")).isEqualTo("안녕하세요, Spring"));
	}

	@Test
	void 애플리케이션을_실행하면_목록_파일로_자동_구성이_적용된다(CapturedOutput output) {
		SpringApplication app = new SpringApplication(DemoApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		try (ConfigurableApplicationContext context = app.run()) {
			assertThat(output.getOut()).contains("Hello, Spring");
		}
	}

	@Test
	void 속성으로_끄면_빈이_없다(CapturedOutput output) {
		SpringApplication app = new SpringApplication(DemoApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		try (ConfigurableApplicationContext context = app.run("--greeting.enabled=false")) {
			assertThat(output.getOut()).contains("빈 없음");
		}
	}

	@Configuration
	static class MyGreetingConfig {

		@Bean
		GreetingService greetingService() {
			return new GreetingService("안녕하세요");
		}
	}
}
