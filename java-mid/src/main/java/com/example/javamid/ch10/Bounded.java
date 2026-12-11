package com.example.javamid.ch10;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 중급 10편 "대기열 크기 제한" 절.
 * 스레드 2개와 크기 2인 대기열로 풀을 만들고, 1초가 걸리는 작업 6건을 맡긴다.
 * 작업 1과 2는 스레드가 바로 실행하고, 3과 4는 대기열에 들어간다.
 * 스레드가 모두 실행 중이고 대기열도 가득 찬 뒤에 들어온 5와 6은 RejectedExecutionException 으로 거부된다.
 * Executors.newFixedThreadPool 은 대기열 크기에 제한이 없어, 작업이 몰리면 대기열이 메모리를 계속 차지한다.
 */
public class Bounded {
    public static void main(String[] args) throws InterruptedException {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                2, 2, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(2));
        for (int i = 1; i <= 6; i++) {
            int no = i;
            try {
                pool.execute(() -> sleep(1000));
                System.out.println("작업 " + no + " 접수, 대기열 " + pool.getQueue().size() + "건");
            } catch (RejectedExecutionException e) {
                System.out.println("작업 " + no + " 거부: " + e.getClass().getSimpleName());
            }
        }
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
