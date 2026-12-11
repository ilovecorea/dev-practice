package com.example.javamid.ch12;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * 중급 12편 "synchronized와 고정 현상" 절.
 * 가상 스레드 20개가 각각 1초를 기다린다. 인자가 없으면 synchronized 블록 안에서, lock 을 넘기면 ReentrantLock 으로
 * 잠근 뒤 기다린다. 작업마다 잠금 객체가 달라서 잠금을 얻으려고 서로 기다리지는 않는다.
 *  - Java 21: synchronized 블록 안에서 기다리는 가상 스레드는 캐리어 스레드를 내려놓지 못한다(고정, pinning).
 *    캐리어 스레드를 2개로 줄이면 2건씩 10번에 나눠 처리해 10초쯤 걸린다. ReentrantLock 은 1초쯤 걸린다.
 *  - Java 25: synchronized 에서도 고정되지 않는다(JEP 491, Java 24). 두 방식 모두 1초쯤 걸린다.
 * 이 프로젝트는 Java 25로 실행하므로 1초 남짓이 나온다. Java 21과 비교한 결과는 versions/ch12/Pinning 에 있다.
 *
 * <pre>
 *   ./gradlew -q run -Pexample=ch12.Pinning --args=lock
 * </pre>
 */
public class Pinning {
    public static void main(String[] args) {
        boolean useLock = args.length > 0 && args[0].equals("lock");
        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 20).forEach(i -> executor.submit(() -> {
                if (useLock) {
                    ReentrantLock lock = new ReentrantLock();
                    lock.lock();
                    try {
                        sleep();
                    } finally {
                        lock.unlock();
                    }
                } else {
                    synchronized (new Object()) {
                        sleep();
                    }
                }
            }));
        }
        System.out.printf("%s: 1초 작업 20건 %.1f초%n",
                useLock ? "ReentrantLock" : "synchronized", (System.nanoTime() - start) / 1e9);
    }

    static void sleep() {
        try {
            Thread.sleep(Duration.ofSeconds(1));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
