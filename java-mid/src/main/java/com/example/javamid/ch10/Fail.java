package com.example.javamid.ch10;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * 중급 10편 "작업 예외와 스레드 풀 종료" 절.
 *  - execute 로 맡긴 작업의 예외: 작업 스레드가 예외로 끝나면서 표준 오류에 스택 트레이스가 출력된다.
 *  - submit 으로 맡긴 작업의 예외: Future 안에 저장되고 출력되지 않는다. get() 을 호출해야
 *    ExecutionException 으로 감싸져 나온다.
 * 그래서 submit 으로 맡긴 작업은 get() 으로 결과를 확인하거나, 작업 코드 안에서 예외를 잡아 로그로 남긴다.
 *
 * 실행하면 "Exception in thread "pool-1-thread-1" java.lang.IllegalStateException: execute 작업 실패" 로 시작하는
 * 스택 트레이스가 표준 오류에 나온다. 이것은 예제가 일부러 낸 것이다. 테스트는 표준 출력의 두 줄만 확인한다.
 */
public class Fail {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        pool.execute(() -> { throw new IllegalStateException("execute 작업 실패"); });
        Future<?> f = pool.submit(() -> { throw new IllegalStateException("submit 작업 실패"); });
        Thread.sleep(500);
        System.out.println("submit 작업 완료 여부: " + f.isDone());

        try {
            f.get();
        } catch (ExecutionException e) {
            System.out.println("get()에서 받은 예외: " + e.getCause());
        }
        pool.shutdown();
    }
}
