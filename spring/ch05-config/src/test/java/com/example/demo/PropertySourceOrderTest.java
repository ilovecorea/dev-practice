package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// 5편 "설정 소스의 순서"의 표 1: 설정 소스를 하나씩 더하며 출력되는 app.greeting 값을 확인한다.
// 글은 jar 안 값을 jar-base, jar-prod 로 적었고, 이 프로젝트의 application.yml 에는 기본 인사말, 운영 인사말이 있다.
class PropertySourceOrderTest {

	@TempDir
	Path dir;

	@Test
	void 앞에_있는_설정_소스의_값이_적용된다() throws Exception {
		// 1. jar 안 기본 파일
		assertThat(AppProcess.run(dir).greeting()).isEqualTo("기본 인사말");
		// 2. jar 안 prod 프로필 문서
		assertThat(AppProcess.run(dir, "--spring.profiles.active=prod").greeting()).isEqualTo("운영 인사말");
		// 3. jar 밖 기본 파일: prod 를 활성화해도 jar 안 프로필 문서보다 앞선다.
		Files.writeString(dir.resolve("application.properties"), "app.greeting=external-base\n");
		assertThat(AppProcess.run(dir, "--spring.profiles.active=prod").greeting()).isEqualTo("external-base");
		// 4. jar 밖 config/ 폴더의 기본 파일
		Files.createDirectories(dir.resolve("config"));
		Files.writeString(dir.resolve("config/application.properties"), "app.greeting=external-config-dir\n");
		assertThat(AppProcess.run(dir).greeting()).isEqualTo("external-config-dir");
		// 5. jar 밖 prod 프로필 파일
		Files.writeString(dir.resolve("application-prod.properties"), "app.greeting=external-prod\n");
		assertThat(AppProcess.run(dir, "--spring.profiles.active=prod").greeting()).isEqualTo("external-prod");
		// 6. 환경 변수
		assertThat(AppProcess.run(dir, Map.of("APP_GREETING", "env"), List.of()).greeting()).isEqualTo("env");
		// 7. 자바 시스템 속성
		assertThat(AppProcess.run(dir, Map.of("APP_GREETING", "env"), List.of("-Dapp.greeting=sysprop")).greeting())
			.isEqualTo("sysprop");
		// 8. 명령줄 인수
		assertThat(AppProcess.run(dir, Map.of("APP_GREETING", "env"), List.of("-Dapp.greeting=sysprop"),
				"--app.greeting=cmdline").greeting()).isEqualTo("cmdline");
	}

	@Test
	void 목록은_우선순위가_높은_소스의_목록으로_통째로_바뀐다() throws Exception {
		// 표 2: notice.receivers[0] 의 환경 변수 이름은 NOTICE_RECEIVERS_0_
		AppProcess.Result result = AppProcess.run(dir, Map.of("NOTICE_RECEIVERS_0_", "x@example.com"), List.of());
		assertThat(result.output()).contains("receivers=[x@example.com]]");
	}

	@Test
	void jar_밖_프로필_파일에는_spring_profiles_active를_적을_수_없다() throws Exception {
		Files.writeString(dir.resolve("application-prod.properties"), "spring.profiles.active=local\n");
		AppProcess.Result result = AppProcess.run(dir, "--spring.profiles.active=prod");
		assertThat(result.exitCode()).isNotZero();
		assertThat(result.output()).contains(
				"InvalidConfigDataPropertyException: Property 'spring.profiles.active' imported from location 'file [application-prod.properties]' is invalid in a profile specific resource");
	}

	@Test
	void optional을_빼면_파일이_없을_때_시작에_실패한다() throws Exception {
		AppProcess.Result result = AppProcess.run(dir, "--spring.config.import=file:./secret.properties");
		assertThat(result.exitCode()).isNotZero();
		assertThat(result.output())
			.contains("Config data resource 'file [secret.properties]' via location 'file:./secret.properties' does not exist")
			.contains("Check that the value 'file:./secret.properties' is correct, or prefix it with 'optional:'");
	}

	@Test
	void optional이_있으면_secret_properties를_가져온다() throws Exception {
		Files.writeString(dir.resolve("secret.properties"), "notice.sender=secret@example.com\n");
		assertThat(AppProcess.run(dir).output()).contains("sender=secret@example.com");
	}
}
