package com.example.demo;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * 테스트에서 curl 대신 쓰는 작은 HTTP 도우미.
 * 상태 코드와 본문을 그대로 돌려주므로, 글의 curl 출력과 바로 비교할 수 있다.
 */
final class Http {

	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

	private Http() {
	}

	static HttpResponse<String> get(int port, String path) throws IOException, InterruptedException {
		return send(HttpRequest.newBuilder(uri(port, path)).GET().build());
	}

	// 다른 호스트(예: Testcontainers 컨테이너)에 보낼 때 쓴다.
	static HttpResponse<String> get(String host, int port, String path) throws IOException, InterruptedException {
		return send(HttpRequest.newBuilder(URI.create("http://" + host + ":" + port + path)).GET().build());
	}

	static HttpResponse<String> post(int port, String path) throws IOException, InterruptedException {
		return send(HttpRequest.newBuilder(uri(port, path)).POST(HttpRequest.BodyPublishers.noBody()).build());
	}

	private static URI uri(int port, String path) {
		return URI.create("http://localhost:" + port + path);
	}

	private static HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
		return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
	}
}
