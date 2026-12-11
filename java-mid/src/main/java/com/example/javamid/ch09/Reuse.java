package com.example.javamid.ch09;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * 중급 9편 "HttpClient 재사용" 절.
 * HttpClient 는 응답을 받은 뒤에도 연결을 보관했다가 같은 서버로 가는 다음 요청에 쓴다.
 * HttpClient 하나로 요청 2건을 보내고, 요청마다 HttpClient 를 새로 만들어 2건을 더 보낸다.
 *
 * 글에서는 -Djdk.httpclient.HttpClient.log=requests 로 로그를 켜고 "Local port" 줄을 비교한다.
 * 앞의 두 요청은 같은 로컬 포트를, 뒤의 두 요청은 서로 다른 포트를 쓴다.
 * 로컬 포트 번호는 실행할 때마다 달라서, 여기서는 모의 서버가 본 연결 수를 출력한다(마지막 줄은 실습용으로 더한 것이다).
 * 요청은 4건이지만 연결은 3개다.
 */
public class Reuse {
    public static void main(String[] args) throws Exception {
        try (MockServer server = MockServer.start(0)) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(server.url("/accounts/1001"))).build();
            HttpClient shared = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
            for (int i = 0; i < 2; i++) {
                shared.send(request, HttpResponse.BodyHandlers.discarding());
            }
            for (int i = 0; i < 2; i++) {
                HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()
                        .send(request, HttpResponse.BodyHandlers.discarding());
            }
            System.out.println("요청 4건, 연결 " + server.connections() + "개");
        }
    }
}
