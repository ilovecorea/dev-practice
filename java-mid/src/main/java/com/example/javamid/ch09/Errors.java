package com.example.javamid.ch09;

import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * 중급 9편 "시간 제한과 오류 처리" 절.
 * 시간 제한은 두 가지다.
 *  - HttpClient.Builder 의 connectTimeout: 새 연결을 맺는 시간을 제한한다(여기서는 2초).
 *  - HttpRequest.Builder 의 timeout: send 를 호출한 뒤 응답을 받을 때까지의 시간을 제한한다.
 *
 * 글의 코드는 주소와 요청 시간 제한을 실행 인자로 받는다. 인자를 주면 글과 같이 동작한다.
 * <pre>
 *   ./gradlew -q run -Pexample=ch09.Errors --args="http://127.0.0.1:8080/slow 1"
 * </pre>
 * 인자가 없으면 모의 서버를 띄워 글의 표 3 가운데 네 가지를 차례로 실행한다.
 *  - 응답 지연(/slow, 1초): HttpTimeoutException: request timed out
 *  - 서버 오류(/error): 500 응답. 오류 응답은 예외가 아니므로 상태 코드를 직접 확인해야 한다.
 *  - 리다이렉트(/old): HttpClient 는 기본값으로 리다이렉트를 따라가지 않아 302 와 Location 헤더를 그대로 받는다.
 *  - 연결 거부(열려 있지 않은 포트): ConnectException
 * 표 3의 "연결 지연"(응답하는 장비가 없는 주소 10.255.255.1)은 네트워크 환경에 따라 결과가 달라서 넣지 않았다.
 * 걸린 시간은 실행할 때마다 조금씩 달라서, 테스트는 그 줄의 모양만 확인한다.
 */
public class Errors {
    public static void main(String[] args) throws Exception {
        if (args.length == 2) {
            call(args[0], Long.parseLong(args[1]));
            return;
        }
        try (MockServer server = MockServer.start(0)) {
            call(server.url("/slow"), 1);
            call(server.url("/error"), 5);
            call(server.url("/old"), 5);
            call("http://127.0.0.1:" + closedPort() + "/", 5);
        }
    }

    /** 글의 Errors.main 본문이다. */
    static void call(String url, long timeoutSeconds) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .build();
        long start = System.nanoTime();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.statusCode() + " " + response.body());
            response.headers().firstValue("Location").ifPresent(l -> System.out.println("Location: " + l));
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            System.out.printf("%.1f초%n", (System.nanoTime() - start) / 1e9);
        }
    }

    /** 실행 중인 서버가 없는 포트 번호를 구한다. 빈 포트를 잠깐 열었다가 닫는다. */
    static int closedPort() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
