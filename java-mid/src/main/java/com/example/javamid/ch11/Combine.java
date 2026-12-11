package com.example.javamid.ch11;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 중급 11편 "여러 작업 조합" 절.
 *  - thenCombine: 서로 관계없는 두 작업을 각각 시작해 두고 결과를 합친다.
 *    1.0초짜리 고객 조회와 1.5초짜리 잔액 조회가 동시에 실행되므로 2.5초가 아니라 1.5초가 걸린다.
 *  - thenCompose: 앞 작업의 결과가 있어야 시작할 수 있는 작업을 잇는다.
 *    0.5초짜리 계좌 조회가 끝난 뒤 0.5초짜리 한도 조회를 시작하므로 1.0초가 걸린다.
 * 걸린 시간은 실행할 때마다 조금씩 달라서, 테스트는 그 줄의 모양만 확인한다.
 */
public class Combine {
    public static void main(String[] args) {
        // 글에서는 pool 이 static 필드다. 같은 JVM에서 다시 실행할 수 있게 여기서는 main 안에서 만든다.
        ExecutorService pool = Executors.newFixedThreadPool(4);
        long start = System.nanoTime();
        CompletableFuture<String> customer = CompletableFuture.supplyAsync(() -> call("고객 홍길동", 1000), pool);
        CompletableFuture<Integer> balance = CompletableFuture.supplyAsync(() -> call(50_000, 1500), pool);

        String result = customer
                .thenCombine(balance, (c, b) -> c + ", 잔액 " + b + "원")
                .join();
        System.out.println(result);
        System.out.printf("thenCombine: %.1f초%n", (System.nanoTime() - start) / 1e9);

        start = System.nanoTime();
        String limit = CompletableFuture.supplyAsync(() -> call("1001", 500), pool)
                .thenCompose(id -> CompletableFuture.supplyAsync(() -> call("계좌 " + id + " 한도 300만원", 500), pool))
                .join();
        System.out.println(limit);
        System.out.printf("thenCompose: %.1f초%n", (System.nanoTime() - start) / 1e9);
        pool.shutdown();
    }

    /** ms 밀리초를 기다린 뒤 value 를 반환한다. 외부 시스템 조회를 대신한다. */
    static <T> T call(T value, long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return value;
    }
}
