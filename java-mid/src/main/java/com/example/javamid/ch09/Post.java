package com.example.javamid.ch09;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * 중급 9편 "POST로 JSON 보내기" 절.
 * 본문이 있는 요청은 POST(BodyPublishers.ofString(json)) 로 요청 방식과 본문을 함께 지정하고,
 * Content-Type 헤더는 직접 적는다. JSON 문자열은 텍스트 블록(Java 15, LTS 기준 Java 17)으로 적었다.
 * 첫 줄은 모의 서버가 출력한 것이다. 글에서는 서버를 실행한 터미널에 출력되지만,
 * 여기서는 서버와 예제가 한 프로세스에서 실행되므로 같은 출력에 섞여 나온다.
 */
public class Post {
    public static void main(String[] args) throws Exception {
        try (MockServer server = MockServer.start(0)) {
            String json = """
                    {"from":"1001","to":"2002","amount":10000}""";
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(server.url("/transfers")))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.statusCode() + " " + response.body());
        }
    }
}
