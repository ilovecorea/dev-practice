package com.example.javamid.ch11;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 중급 11편 "allOf와 anyOf" 절.
 * 응답 시간이 1.2초, 0.8초, 1.5초인 세 은행에 조회를 보낸다.
 *  - allOf: 모두 끝나기를 기다린다. 반환 타입이 CompletableFuture<Void> 라서 결과는 원래 목록에서 join() 으로 꺼낸다.
 *    가장 느린 응답에 맞춰 1.5초가 걸린다.
 *  - anyOf: 가장 먼저 끝난 결과 하나만 쓴다. 0.8초가 걸린다. 나머지 두 조회는 취소되지 않고 끝까지 실행된다.
 * 걸린 시간은 실행할 때마다 조금씩 달라서, 테스트는 그 줄의 모양만 확인한다.
 */
public class AllOf {
    public static void main(String[] args) {
        // 글에서는 pool 이 static 필드다. 같은 JVM에서 다시 실행할 수 있게 여기서는 main 안에서 만든다.
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<String> banks = List.of("A은행", "B은행", "C은행");

        long start = System.nanoTime();
        List<CompletableFuture<String>> futures = banks.stream()
                .map(bank -> CompletableFuture.supplyAsync(() -> inquiry(bank), pool))
                .toList();
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        futures.forEach(f -> System.out.println(f.join()));
        System.out.printf("allOf: %.1f초%n", (System.nanoTime() - start) / 1e9);

        start = System.nanoTime();
        Object fastest = CompletableFuture.anyOf(banks.stream()
                .map(bank -> CompletableFuture.supplyAsync(() -> inquiry(bank), pool))
                .toArray(CompletableFuture[]::new)).join();
        System.out.println(fastest);
        System.out.printf("anyOf: %.1f초%n", (System.nanoTime() - start) / 1e9);
        pool.shutdown();
    }

    static String inquiry(String bank) {
        long ms = switch (bank) {
            case "A은행" -> 1200;
            case "B은행" -> 800;
            default -> 1500;
        };
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return bank + " 응답(" + ms + "ms)";
    }
}
