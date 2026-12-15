package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

// 원고에서 같은 jar 를 18081, 18082 포트로 띄워 확인한 내용을 테스트로 옮겼다.
// 같은 앱을 무작위 포트로 두 번 띄우고, 두 앱이 Redis 컨테이너 하나에 세션을 저장하게 한다.
@Testcontainers
class TwoServerSessionTest {

	@Container
	static GenericContainer<?> redis = new GenericContainer<>("redis:8.4").withExposedPorts(6379);

	static ConfigurableApplicationContext serverA;

	static ConfigurableApplicationContext serverB;

	@BeforeAll
	static void startServers() {
		serverA = start();
		serverB = start();
	}

	@AfterAll
	static void stopServers() {
		serverA.close();
		serverB.close();
	}

	static ConfigurableApplicationContext start() {
		// 명령줄 인자로 넘겨야 application.yaml 의 값보다 먼저 적용된다.
		return new SpringApplicationBuilder(DemoApplication.class)
			.run("--server.port=0", "--spring.data.redis.host=" + redis.getHost(),
					"--spring.data.redis.port=" + redis.getMappedPort(6379));
	}

	static String url(ConfigurableApplicationContext server, String path) {
		return "http://localhost:" + server.getEnvironment().getProperty("local.server.port") + path;
	}

	// 사용자마다 쿠키 저장소가 따로 있는 클라이언트를 쓴다. 쿠키는 포트를 가리지 않으므로 두 서버에 같은 쿠키가 간다.
	static HttpClient client() {
		return HttpClient.newBuilder().cookieHandler(new CookieManager())
			.followRedirects(HttpClient.Redirect.NEVER).build();
	}

	static HttpResponse<String> send(HttpClient client, String method, String url) throws Exception {
		return client.send(HttpRequest.newBuilder(URI.create(url)).method(method, HttpRequest.BodyPublishers.noBody()).build(),
				HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
	}

	// 로그인 화면의 CSRF 토큰을 읽어 함께 보낸다.
	static void login(HttpClient client, ConfigurableApplicationContext server, String user, String password)
			throws Exception {
		String page = send(client, "GET", url(server, "/login")).body();
		Matcher matcher = Pattern.compile("name=\"_csrf\" type=\"hidden\" value=\"([^\"]*)\"").matcher(page);
		assertThat(matcher.find()).isTrue();
		String form = "username=" + user + "&password=" + password + "&_csrf=" + matcher.group(1);
		var response = client.send(HttpRequest.newBuilder(URI.create(url(server, "/login")))
			.header("Content-Type", "application/x-www-form-urlencoded")
			.POST(HttpRequest.BodyPublishers.ofString(form))
			.build(), HttpResponse.BodyHandlers.ofString());
		assertThat(response.statusCode()).isEqualTo(302);
	}

	static String sessionId(String meJson) {
		Matcher matcher = Pattern.compile("\"sessionId\":\"([^\"]*)\"").matcher(meJson);
		assertThat(matcher.find()).isTrue();
		return matcher.group(1);
	}

	@Test
	void 한_서버에서_로그인한_세션을_다른_서버에서_읽는다() throws Exception {
		HttpClient hong = client();
		login(hong, serverA, "hong", "hong1234");

		String fromA = send(hong, "GET", url(serverA, "/me")).body();
		String fromB = send(hong, "GET", url(serverB, "/me")).body();
		assertThat(fromB).contains("\"user\":\"hong\"", "\"timeoutSeconds\":600");
		assertThat(sessionId(fromB)).isEqualTo(sessionId(fromA));

		send(hong, "POST", url(serverA, "/cart?name=book"));
		assertThat(send(hong, "GET", url(serverB, "/cart")).body()).contains("\"lastItem\":\"book\"");
	}

	@Test
	void 세션_키는_member_session_접두사로_저장된다() throws Exception {
		HttpClient hong = client();
		login(hong, serverA, "hong", "hong1234");

		String keys = redis.execInContainer("redis-cli", "keys", "*").getStdout();
		assertThat(keys).contains("member:session:sessions:", "member:session:sessions:expires:",
				"member:session:index:org.springframework.session.FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME:hong");
	}

	@Test
	void 관리자가_사용자의_세션을_지우면_모든_서버에서_로그아웃된다() throws Exception {
		HttpClient hong1 = client();
		HttpClient hong2 = client();
		HttpClient admin = client();
		login(hong1, serverA, "hong", "hong1234");
		login(hong2, serverB, "hong", "hong1234");
		login(admin, serverA, "admin", "admin1234");

		// 일반 사용자는 관리 API 를 호출할 수 없다.
		assertThat(send(hong1, "GET", url(serverA, "/admin/sessions/hong")).statusCode()).isEqualTo(403);

		assertThat(send(admin, "DELETE", url(serverB, "/admin/sessions/hong")).body()).matches("\\{\"deleted\":\\d+}");

		var me1 = send(hong1, "GET", url(serverA, "/me"));
		var me2 = send(hong2, "GET", url(serverB, "/me"));
		assertThat(me1.statusCode()).isEqualTo(302);
		assertThat(me1.headers().firstValue("Location").orElseThrow()).endsWith("/login");
		assertThat(me2.statusCode()).isEqualTo(302);
	}
}
