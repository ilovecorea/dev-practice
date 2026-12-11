package com.example.javamid.ch09;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;

/**
 * 중급 9편 "Java 25의 응답 본문 크기 제한" 절.
 * BodyHandlers.limiting 으로 응답 본문 크기를 20바이트로 제한한다. 계좌 정보 응답은 49바이트라서 IOException 이 발생한다.
 * 글에서는 예외가 main 밖으로 나가 스택 트레이스가 출력된다. 여기서는 예외를 잡아 종류와 메시지만 출력한다.
 * Java 21에서는 limiting 이 없어 컴파일되지 않는다(versions/ch09/Limit).
 */
public class Limit {
    public static void main(String[] args) throws Exception {
        try (MockServer server = MockServer.start(0)) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(server.url("/accounts/1001"))).build();
            try (HttpClient client = HttpClient.newHttpClient()) {
                var response = client.send(request, BodyHandlers.limiting(BodyHandlers.ofString(), 20));
                System.out.println(response.statusCode() + " " + response.body());
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
