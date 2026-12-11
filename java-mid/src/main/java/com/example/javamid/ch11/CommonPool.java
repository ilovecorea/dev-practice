package com.example.javamid.ch11;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;

/**
 * 중급 11편 "공용 풀과 전용 스레드 풀" 절.
 * 실행기를 지정하지 않은 Async 메서드는 ForkJoinPool.commonPool() 에서 실행된다.
 * 공용 풀의 병렬 수준은 CPU 코어 수보다 하나 적다. 1초씩 기다리는 작업 20건을 맡기면 여러 차례로 나눠 실행한다.
 * 글의 PC(CPU 12개, 병렬 수준 11)에서는 공용 풀이 2.0초, 스레드 20개짜리 전용 풀이 1.0초 걸렸다.
 * 외부 API나 DB를 기다리는 작업은 전용 스레드 풀을 만들어 실행기로 넘긴다.
 *
 * CPU 수와 공용 풀의 시간은 PC마다 달라서, 테스트는 줄의 모양만 확인한다.
 */
public class CommonPool {
    public static void main(String[] args) {
        System.out.println("CPU " + Runtime.getRuntime().availableProcessors()
                + "개, 공용 풀 병렬 수준 " + ForkJoinPool.getCommonPoolParallelism());
        run("공용 풀", null);
        ExecutorService pool = Executors.newFixedThreadPool(20);
        run("전용 풀 20개", pool);
        pool.shutdown();
    }

    static void run(String label, ExecutorService pool) {
        long start = System.nanoTime();
        List<CompletableFuture<Void>> list = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Runnable task = () -> sleep(1000);
            list.add(pool == null ? CompletableFuture.runAsync(task) : CompletableFuture.runAsync(task, pool));
        }
        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        System.out.printf("%s: 1초 작업 20건 %.1f초%n", label, (System.nanoTime() - start) / 1e9);
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
