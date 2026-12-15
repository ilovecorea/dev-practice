package com.example.demo;

import java.time.Duration;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.MountableFile;

// 클라이언트 등록의 issuer-uri 는 앱이 시작할 때 인증 서버에 접속해 엔드포인트 목록을 읽는다.
// 그래서 @WebMvcTest 도 인증 서버가 떠 있어야 시작한다. 테스트 클래스들이 Keycloak 컨테이너 하나를 함께 쓰도록
// 이 클래스를 상속하게 하고, 컨테이너는 JVM 안에서 한 번만 띄운다(끝나면 Testcontainers 가 정리한다).
abstract class KeycloakTestSupport {

	static final GenericContainer<?> KEYCLOAK = new GenericContainer<>("quay.io/keycloak/keycloak:26.8.2")
		.withExposedPorts(8080)
		.withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", "admin")
		.withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", "admin")
		// 원고의 kc/member-realm.json 을 컨테이너의 가져오기 폴더에 넣고 --import-realm 으로 읽게 한다.
		.withCopyFileToContainer(MountableFile.forHostPath("kc/member-realm.json"),
				"/opt/keycloak/data/import/member-realm.json")
		.withCommand("start-dev", "--import-realm")
		.waitingFor(Wait.forHttp("/realms/member/.well-known/openid-configuration")
			.forPort(8080)
			.withStartupTimeout(Duration.ofMinutes(3)));

	static {
		KEYCLOAK.start();
	}

	static String issuer() {
		return "http://localhost:" + KEYCLOAK.getMappedPort(8080) + "/realms/member";
	}

	// application.yaml 의 localhost:8180 대신 컨테이너의 주소를 쓴다.
	@DynamicPropertySource
	static void keycloakProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.security.oauth2.client.provider.keycloak.issuer-uri", KeycloakTestSupport::issuer);
		registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", KeycloakTestSupport::issuer);
	}
}
