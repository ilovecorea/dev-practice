package com.example.javamid.ch11;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * 중급 11편 "예외와 시간 제한" 절.
 * 작업에서 발생한 예외는 join() 이나 get() 을 호출하거나 exceptionally, handle 로 처리 작업을 등록해야 드러난다.
 *  - join(): CompletionException 으로 감싸 던진다(비검사 예외).
 *  - get(): ExecutionException 으로 감싸 던진다(검사 예외).
 *  - exceptionally: 예외를 받아 대신할 값을 돌려준다.
 *  - handle: 성공한 값과 예외를 함께 받는다. 성공이면 예외가 null 이다.
 * 마지막 작업(10 / 0)은 아무도 결과를 확인하지 않아, 예외가 어디에도 출력되지 않는다.
 */
public class Fail {
    public static void main(String[] args) throws InterruptedException {
        CompletableFuture<Integer> balance = CompletableFuture.supplyAsync(() -> {
            throw new IllegalStateException("잔액 조회 실패");
        });

        try {
            balance.join();
        } catch (Exception e) {
            System.out.println("join: " + e);
        }
        try {
            balance.get();
        } catch (ExecutionException e) {
            System.out.println("get: " + e);
        }

        int recovered = balance.exceptionally(e -> {
            System.out.println("exceptionally가 받은 예외: " + e);
            return 0;
        }).join();
        System.out.println("복구한 값: " + recovered);

        String handled = balance.handle((value, e) -> e == null ? "잔액 " + value : "조회 실패").join();
        System.out.println("handle: " + handled);

        CompletableFuture.supplyAsync(() -> 10 / 0)
                .thenAccept(v -> System.out.println("결과: " + v));
        Thread.sleep(500);
        System.out.println("결과를 기다리지 않은 작업의 예외는 출력되지 않음");
    }
}
