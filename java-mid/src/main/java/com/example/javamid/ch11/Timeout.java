package com.example.javamid.ch11;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 중급 11편 "orTimeout과 completeOnTimeout" 절. Java 9에서 추가되어 LTS 버전 기준으로 Java 11부터 쓸 수 있다.
 *  - orTimeout: 시간 제한을 넘기면 CompletableFuture 를 TimeoutException 으로 실패 처리한다.
 *  - completeOnTimeout: 시간 제한을 넘기면 기본값으로 완료한다.
 * 두 메서드는 CompletableFuture 의 결과만 정할 뿐 실행 중인 작업은 멈추지 않는다.
 * 3초가 걸리는 조회 두 건은 시간 제한(1초)이 지난 뒤에도 끝까지 실행되어 마지막 두 줄을 출력한다.
 * Java 8에서는 컴파일되지 않는다(versions/ch11/Timeout).
 */
public class Timeout {
    public static void main(String[] args) throws InterruptedException {
        long start = System.nanoTime();
        try {
            CompletableFuture.supplyAsync(() -> slow("대외 기관 응답"))
                    .orTimeout(1, TimeUnit.SECONDS)
                    .join();
        } catch (Exception e) {
            System.out.printf("orTimeout: %s (%.1f초)%n", e, (System.nanoTime() - start) / 1e9);
        }

        start = System.nanoTime();
        String value = CompletableFuture.supplyAsync(() -> slow("대외 기관 응답"))
                .completeOnTimeout("기본값", 1, TimeUnit.SECONDS)
                .join();
        System.out.printf("completeOnTimeout: %s (%.1f초)%n", value, (System.nanoTime() - start) / 1e9);
        Thread.sleep(2500);
    }

    static String slow(String value) {
        try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        System.out.println("시간 초과 뒤에도 작업은 끝까지 실행: " + value);
        return value;
    }
}
