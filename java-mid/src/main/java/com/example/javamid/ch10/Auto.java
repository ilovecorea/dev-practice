package com.example.javamid.ch10;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 중급 10편 "Java 21의 ExecutorService 종료" 절.
 * Java 21부터 ExecutorService 를 try-with-resources 문에 넣을 수 있다(close() 의 도입 버전은 19다).
 * 블록이 끝날 때 close() 가 맡긴 작업을 모두 기다린 뒤 스레드 풀을 종료한다.
 * close() 는 시간 제한 없이 기다리므로, 끝나지 않는 작업이 있으면 close() 도 끝나지 않는다.
 *
 * 세 작업을 스레드 2개가 나눠 실행하므로 "작업 N" 줄의 순서는 실행할 때마다 달라질 수 있다.
 * 테스트는 줄의 순서를 보지 않는다. Java 17 이하에서는 컴파일되지 않는다(versions/ch10/Auto).
 */
public class Auto {
    public static void main(String[] args) {
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (int i = 1; i <= 3; i++) {
                int no = i;
                pool.submit(() -> System.out.println("작업 " + no + ": " + Thread.currentThread().getName()));
            }
        }
        System.out.println("모든 작업 종료");
    }
}
