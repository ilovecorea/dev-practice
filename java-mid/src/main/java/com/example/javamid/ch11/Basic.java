package com.example.javamid.ch11;

import java.util.concurrent.CompletableFuture;

/**
 * 중급 11편 "Future와 CompletableFuture" 절.
 * supplyAsync 는 작업을 공용 풀(ForkJoinPool.commonPool)에 맡기고, thenApply 는 다음 작업을 등록한 뒤 바로 반환한다.
 * join() 은 get() 처럼 결과가 나올 때까지 기다리지만 검사 예외를 던지지 않는다.
 *
 * 글의 출력은 "main은 기다리지 않고 계속 실행" 이 첫 줄이다. 다만 main 스레드와 공용 풀 스레드가 따로 출력하므로
 * 앞의 세 줄은 순서가 바뀔 수 있고, 스레드 이름의 번호도 달라질 수 있다. 테스트는 줄의 순서를 보지 않는다.
 */
public class Basic {
    public static void main(String[] args) {
        CompletableFuture<String> future = CompletableFuture
                .supplyAsync(() -> {
                    System.out.println("조회: " + Thread.currentThread().getName());
                    return "1001";
                })
                .thenApply(id -> {
                    System.out.println("변환: " + Thread.currentThread().getName());
                    return "계좌 " + id;
                });
        System.out.println("main은 기다리지 않고 계속 실행");
        System.out.println(future.join());
    }
}
