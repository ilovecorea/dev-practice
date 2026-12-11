package com.example.javamid.ch10;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 중급 10편 "ExecutorService로 스레드 풀 사용하기" 절.
 * 1초가 걸리는 작업 10건을 스레드 풀에 맡긴다. 풀의 스레드 수는 실행 인자로 받는다.
 * invokeAll 은 작업을 모두 실행한 뒤 Future 목록을 반환하고, Future.get() 으로 각 작업의 반환값을 꺼낸다.
 * 글의 결과는 스레드 1개 10.0초, 4개 3.0초(4건, 4건, 2건), 10개 1.0초다.
 *
 * <pre>
 *   ./gradlew -q run -Pexample=ch10.Pool --args=10
 * </pre>
 * 글의 코드는 인자가 꼭 있어야 한다. 여기서는 인자가 없으면 4개로 실행한다.
 * 스레드 이름의 번호와 걸린 시간은 실행할 때마다 달라서, 테스트는 줄의 모양만 확인한다.
 */
public class Pool {
    public static void main(String[] args) throws Exception {
        int threads = args.length > 0 ? Integer.parseInt(args[0]) : 4;
        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            int no = i;
            tasks.add(() -> {
                Thread.sleep(1000);
                return "작업 " + no + " 완료: " + Thread.currentThread().getName();
            });
        }

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        long start = System.nanoTime();
        List<Future<String>> results = pool.invokeAll(tasks);
        for (Future<String> f : results) {
            System.out.println(f.get());
        }
        System.out.printf("스레드 %d개: %.1f초%n", threads, (System.nanoTime() - start) / 1e9);
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
    }
}
