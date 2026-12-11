package com.example.javamid.ch09;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 중급 9편 "비동기 요청 보내기" 절.
 * sendAsync 는 응답을 기다리지 않고 CompletableFuture 를 바로 반환한다.
 * 3초 뒤에 응답하는 /slow 에 요청 3건을 동시에 보내므로, 전체 시간은 9초가 아니라 3초 남짓이다.
 * thenApply 와 join 은 중급 11편(ch11)에서 다룬다.
 */
public class Async {
    public static void main(String[] args) throws Exception {
        try (MockServer server = MockServer.start(0)) {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(URI.create(server.url("/slow"))).build();

            long start = System.nanoTime();
            List<CompletableFuture<String>> futures = List.of(1, 2, 3).stream()
                    .map(i -> client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                            .thenApply(r -> i + ": " + r.statusCode() + " " + r.body()))
                    .collect(Collectors.toList());
            futures.forEach(f -> System.out.println(f.join()));
            System.out.printf("비동기 3건: %.1f초%n", (System.nanoTime() - start) / 1e9);
        }
    }
}
