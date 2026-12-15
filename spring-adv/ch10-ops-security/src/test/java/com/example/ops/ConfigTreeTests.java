package com.example.ops;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 「설정 트리 파일」 절. 파일 경로가 속성 이름, 파일 내용이 값이 된다.
 * 명령줄 인수에 비밀값이 남지 않는다.
 */
class ConfigTreeTests {

	@TempDir
	Path secrets;

	@Test
	void secretsAreReadFromFiles() throws Exception {
		// 글의 secrets/app/payment/api-key, secrets/spring/security/user/password 와 같은 구조를 임시 폴더에 만든다.
		Files.createDirectories(this.secrets.resolve("app/payment"));
		Files.createDirectories(this.secrets.resolve("spring/security/user"));
		Files.writeString(this.secrets.resolve("app/payment/api-key"), ActuatorAccessTests.API_KEY);
		Files.writeString(this.secrets.resolve("spring/security/user/password"), ActuatorAccessTests.PASSWORD);

		// java -jar build/libs/ops-0.0.1-SNAPSHOT.jar --spring.config.import=configtree:secrets/
		try (ConfigurableApplicationContext context = new SpringApplicationBuilder(OpsApplication.class).run(
				"--server.port=0", "--management.server.port=0",
				"--spring.config.import=configtree:" + this.secrets + "/")) {
			int port = ((WebServerApplicationContext) context).getWebServer().getPort();
			assertThat(Http.get(port, "/payment/key-length").body()).isEqualTo("18");
			// 비밀번호도 파일에서 읽었으므로 생성된 비밀번호를 쓰지 않는다.
			assertThat(context.getEnvironment().getProperty("spring.security.user.password"))
				.isEqualTo(ActuatorAccessTests.PASSWORD);
		}
	}

}
