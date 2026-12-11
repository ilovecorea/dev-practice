package com.example.javamid.ch09;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * 중급 9편 "Java 21의 close()" 절.
 * Java 21부터 HttpClient 가 AutoCloseable 을 구현한다. try-with-resources 문에 넣으면 블록이 끝날 때
 * 진행 중인 요청을 마치고 자원을 정리한다. 배치 프로그램처럼 한 번 실행하고 끝나는 프로그램에 쓴다.
 * 애플리케이션 전체에서 공유하는 HttpClient 는 요청 처리 코드에서 닫지 않는다.
 * Java 17에서는 컴파일되지 않는다(versions/ch09/Close).
 */
public class Close {
    public static void main(String[] args) throws Exception {
        try (MockServer server = MockServer.start(0)) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(server.url("/accounts/1001"))).build();
            try (HttpClient client = HttpClient.newHttpClient()) {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println(response.statusCode() + " " + response.body());
            }
            System.out.println("HttpClient 종료");
        }
    }
}
