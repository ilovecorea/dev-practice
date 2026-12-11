package com.example.javamid.ch11;

import java.util.concurrent.CompletableFuture;

/**
 * 중급 11편 "Java 21의 state()와 resultNow()" 절. Java 19에서 추가되어 LTS 버전 기준으로 Java 21부터 쓸 수 있다.
 *  - state(): 작업이 실행 중인지, 성공했는지, 실패했는지를 기다리지 않고 확인한다.
 *  - resultNow(): 이미 성공한 작업의 결과를 꺼낸다. 끝나지 않았거나 실패한 작업에는 IllegalStateException 을 던진다.
 *  - exceptionNow(): CompletionException 으로 감싸지 않은 원래 예외를 돌려준다.
 * Java 17에서는 컴파일되지 않는다(versions/ch11/State).
 */
public class State {
    public static void main(String[] args) {
        CompletableFuture<String> ok = CompletableFuture.completedFuture("정상");
        CompletableFuture<String> failed = CompletableFuture.failedFuture(new IllegalStateException("실패"));
        CompletableFuture<String> running = new CompletableFuture<>();

        System.out.println(ok.state() + " " + ok.resultNow());
        System.out.println(failed.state() + " " + failed.exceptionNow());
        System.out.println(running.state());
        try {
            running.resultNow();
        } catch (IllegalStateException e) {
            System.out.println("resultNow: " + e);
        }
    }
}
