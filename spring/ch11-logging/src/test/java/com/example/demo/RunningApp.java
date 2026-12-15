package com.example.demo;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

// java -jar 로 실행한 것처럼 애플리케이션을 띄우고(무작위 포트) curl 처럼 요청을 보낸다.
// 로그 설정은 애플리케이션을 시작할 때마다 새로 적용되므로, 실습마다 애플리케이션을 따로 띄운다.
final class RunningApp implements AutoCloseable {

	private final ConfigurableApplicationContext context;
	private final int port;
	private final HttpClient http = HttpClient.newHttpClient();

	RunningApp(String... args) {
		clearLoggingSystemProperties();
		// 빈 포트를 골라 지정한다. server.port=0 으로 두면 스레드 이름이 http-nio-auto-1-exec-1 처럼 바뀌어
		// 글의 http-nio-18080-exec-1 과 모양이 달라진다.
		int freePort;
		try (ServerSocket socket = new ServerSocket(0)) {
			freePort = socket.getLocalPort();
		}
		catch (IOException ex) {
			throw new IllegalStateException(ex);
		}
		String[] all = new String[args.length + 1];
		all[0] = "--server.port=" + freePort;
		System.arraycopy(args, 0, all, 1, args.length);
		this.context = SpringApplication.run(DemoApplication.class, all);
		this.port = ((WebServerApplicationContext) context).getWebServer().getPort();
	}

	// Spring Boot 는 로그 설정 값(LOG_FILE, CONSOLE_LOG_STRUCTURED_FORMAT 등)을 시스템 속성으로 넘기고,
	// 이미 있는 시스템 속성은 덮어쓰지 않는다. 한 JVM 에서 애플리케이션을 여러 번 띄우므로 앞 실행의 값을 지운다.
	static void clearLoggingSystemProperties() {
		System.getProperties().keySet().removeIf(key -> key.toString().matches("[A-Z][A-Z_]+"));
	}

	HttpResponse<String> get(String path) throws IOException, InterruptedException {
		return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
				HttpResponse.BodyHandlers.ofString());
	}

	@Override
	public void close() {
		context.close();
		clearLoggingSystemProperties();
	}
}
