package com.example.javamid.ch11;

import java.util.concurrent.CompletableFuture;

/**
 * 중급 11편 "Java 17의 exceptionallyCompose" 절. Java 12에서 추가되어 LTS 버전 기준으로 Java 17부터 쓸 수 있다.
 * exceptionally 는 대신할 값을 바로 돌려줘야 한다. exceptionallyCompose 는 작업이 실패했을 때
 * 대신 실행할 비동기 작업(예비 서버 호출)을 이어 붙인다.
 * Java 11에서는 컴파일되지 않는다(versions/ch11/Fallback).
 */
public class Fallback {
    public static void main(String[] args) {
        String result = CompletableFuture.supplyAsync(() -> call("주 서버"))
                .exceptionallyCompose(e -> {
                    System.out.println("주 서버 실패: " + e.getCause().getMessage());
                    return CompletableFuture.supplyAsync(() -> call("예비 서버"));
                })
                .join();
        System.out.println(result);
    }

    static String call(String server) {
        if (server.equals("주 서버")) {
            throw new IllegalStateException("연결 거부");
        }
        return server + " 응답";
    }
}
