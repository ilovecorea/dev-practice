package com.example.javamid.ch12;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * 중급 12편 "동시 실행 수 제한" 절.
 * 가상 스레드는 수를 제한하지 않고 작업마다 만든다. 그래서 DB 연결처럼 수가 정해진 자원은
 * 스레드 풀 크기가 아니라 Semaphore 로 동시 실행 수를 제한한다.
 * 요청 50건을 가상 스레드로 처리하면서 조회(1초)는 동시에 10건까지만 실행한다. 10건씩 다섯 번이라 5초쯤 걸린다.
 * 허가(permit)를 기다리는 가상 스레드는 acquire() 에서 캐리어 스레드를 내려놓는다.
 * 걸린 시간은 실행할 때마다 조금씩 달라서, 테스트는 줄의 모양만 확인한다.
 */
public class Limit {
    static final Semaphore DB_PERMITS = new Semaphore(10);
    static final AtomicInteger running = new AtomicInteger();
    static final AtomicInteger maxRunning = new AtomicInteger();

    public static void main(String[] args) {
        maxRunning.set(0);   // 같은 JVM에서 다시 실행해도 0에서 시작하게 한다(글에는 없는 줄이다).
        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 50).forEach(i -> executor.submit(() -> {
                DB_PERMITS.acquire();
                try {
                    queryDatabase();
                } finally {
                    DB_PERMITS.release();
                }
                return null;
            }));
        }
        System.out.printf("요청 50건, 동시 조회 최대 %d건, %.1f초%n",
                maxRunning.get(), (System.nanoTime() - start) / 1e9);
    }

    static void queryDatabase() throws InterruptedException {
        maxRunning.accumulateAndGet(running.incrementAndGet(), Math::max);
        Thread.sleep(Duration.ofSeconds(1));
        running.decrementAndGet();
    }
}
