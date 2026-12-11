package com.example.javamid.ch09;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * 중급 9편 "GET 요청 보내기" 절.
 * client.send(request, BodyHandlers.ofString()) 는 응답을 모두 받을 때까지 기다린 뒤 HttpResponse 를 반환한다.
 * 상태 코드, HTTP 버전, Content-Type 헤더, 본문을 출력한다. 모의 서버는 HTTP/1.1만 지원해 버전은 HTTP_1_1 이다.
 * BodyHandlers.ofString() 은 Content-Type 헤더의 문자 집합으로 본문을 디코딩하고, 없으면 UTF-8을 쓴다.
 */
public class Get {
    public static void main(String[] args) throws Exception {
        try (MockServer server = MockServer.start(0)) {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(server.url("/accounts/1001")))
                    .header("Accept", "application/json")
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.statusCode() + " " + response.version());
            System.out.println(response.headers().firstValue("Content-Type").orElse("없음"));
            System.out.println(response.body());
        }
    }
}
