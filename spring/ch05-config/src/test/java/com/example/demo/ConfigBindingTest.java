package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.junit.jupiter.api.io.TempDir;

// 5편 "설정값 주입", "프로필", "버전별 차이"의 실행 결과
class ConfigBindingTest {

	@TempDir
	Path dir;

	@Test
	void 기본_실행() throws Exception {
		AppProcess.Result result = AppProcess.run(dir);
		assertThat(result.output())
			.contains("greeting = 기본 인사말")
			.contains("notice = NoticeProperties[sender=ops@example.com, timeout=PT30S, receivers=[a@example.com, b@example.com]]")
			.contains("mail = 콘솔에 출력")
			.contains("No active profile set, falling back to 1 default profile: \"default\"");
	}

	@Test
	void prod_프로필은_두_문서의_값을_합친다() throws Exception {
		AppProcess.Result result = AppProcess.run(dir, "--spring.profiles.active=prod");
		assertThat(result.output())
			.contains("greeting = 운영 인사말")
			.contains("notice = NoticeProperties[sender=ops@example.com, timeout=PT30S, receivers=[oncall@example.com]]")
			.contains("mail = SMTP 서버로 발송")
			// "프로필 그룹": prod 를 활성화하면 proddb, prodmail 도 활성화된다.
			.contains("The following 3 profiles are active: \"prod\", \"proddb\", \"prodmail\"");
	}

	@Test
	void Duration은_5s와_ISO_8601_형식을_받는다() throws Exception {
		assertThat(AppProcess.run(dir, "--notice.timeout=5s").output()).contains("timeout=PT5S");
		assertThat(AppProcess.run(dir, "--notice.timeout=PT1M").output()).contains("timeout=PT1M");
	}

	@Test
	void 변환할_수_없는_값이면_시작에_실패한다() throws Exception {
		AppProcess.Result result = AppProcess.run(dir, "--notice.timeout=5초");
		assertThat(result.exitCode()).isNotZero();
		assertThat(result.output())
			.contains("Property: notice.timeout")
			.contains("Value: \"5초\"")
			.contains("Origin: \"notice.timeout\" from property source \"commandLineArgs\"")
			.contains("'5초' is not a valid duration");
	}

	@Test
	void sender가_없으면_검증에_실패한다() throws Exception {
		// 검증 메시지는 실행한 컴퓨터의 언어 설정을 따르므로, 글과 같게 한국어로 실행한다.
		AppProcess.Result result = AppProcess.run(dir, java.util.Map.of(),
				java.util.List.of("-Duser.language=ko", "-Duser.country=KR"),
				"--spring.config.location=classpath:/no-sender.yml");
		assertThat(result.exitCode()).isNotZero();
		assertThat(result.output())
			.contains("Binding to target com.example.demo.NoticeProperties failed:")
			.contains("Property: notice.sender")
			.contains("Value: \"null\"")
			.contains("Reason: 공백일 수 없습니다");
	}

	@Test
	void properties_파일의_한글은_ISO_8859_1로_읽혀_깨진다() throws Exception {
		// src/test/resources/korean/application.properties 에 UTF-8 로 app.greeting=외부 파일 을 적었다.
		AppProcess.Result result = AppProcess.run(dir,
				"--spring.config.location=classpath:/korean/application.properties,classpath:/no-sender-check.properties");
		String broken = new String("외부 파일".getBytes(java.nio.charset.StandardCharsets.UTF_8),
				java.nio.charset.StandardCharsets.ISO_8859_1);
		assertThat(result.greeting()).isEqualTo(broken);
		// 글의 출력 "ì¸ë¶ íì¼" 은 이 문자열에서 화면에 보이지 않는 제어 문자를 뺀 것이다.
		assertThat(broken.replaceAll("\\p{Cc}", "")).isEqualTo("ì¸ë¶ íì¼");
	}

	@Test
	void import에_encoding을_붙이면_UTF_8로_읽는다() throws Exception {
		AppProcess.Result result = AppProcess.run(dir,
				"--spring.config.import=classpath:/korean/application.properties[encoding=utf-8]");
		assertThat(result.greeting()).isEqualTo("외부 파일");
	}

	@Test
	void 레코드가_아닌_클래스도_생성자가_하나면_생성자로_받는다() {
		// 4.2.0 에서는 시작되고 값이 들어간다(2.7.18 에서는 @ConstructorBinding 이 없으면 시작 실패).
		SpringApplication app = new SpringApplication(DemoApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE);
		try (ConfigurableApplicationContext context = app.run()) {
			assertThat(context.getBean(ClassProperties.class).getName()).isEqualTo("생성자 바인딩");
		}
	}

	@Test
	void spring_profiles_키가_있는_YAML은_시작에_실패한다() throws Exception {
		AppProcess.Result result = AppProcess.run(dir, "--spring.config.location=classpath:/legacy-yaml/application.yml",
				"--spring.profiles.active=prod");
		assertThat(result.exitCode()).isNotZero();
		assertThat(result.output()).contains("InvalidConfigDataPropertyException")
			.contains("Property 'spring.profiles' imported from location 'class path resource [legacy-yaml/application.yml]' is invalid and should be replaced with 'spring.config.activate.on-profile'");
	}

	@Test
	void 프로필_이름에_허용하지_않는_문자가_있으면_시작에_실패한다() throws Exception {
		AppProcess.Result result = AppProcess.run(dir, "--spring.profiles.active=prod#1");
		assertThat(result.exitCode()).isNotZero();
		assertThat(result.output())
			.contains("java.lang.IllegalStateException: Invalid profile property value found in Environment under 'spring.profiles.active'")
			.contains("Profile 'prod#1' must contain a letter, digit or allowed char ('-', '_', '.', '+', '@')");
	}
}
