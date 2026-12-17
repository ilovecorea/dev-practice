import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;

// 연습 문제의 풀이. 출력은 스레드가 실행되는 순서와 상관없이 늘 같다.
public class ExerciseAnswer {

    // 계좌 110-00N 의 잔액은 N 만 원이다. 없는 계좌는 예외를 던진다.
    static long balanceOf(String accountNo) {
        if (accountNo.startsWith("999")) {
            throw new IllegalArgumentException("없는 계좌: " + accountNo);
        }
        return (accountNo.charAt(accountNo.length() - 1) - '0') * 10_000L;
    }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            // 1. 계좌 5개의 잔액을 풀에서 조회하고 Future.get 으로 더한다.
            List<Future<Long>> futures = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                String no = "110-00" + i;
                futures.add(pool.submit(() -> balanceOf(no)));
            }
            long total = 0;
            for (Future<Long> f : futures) {
                total += f.get();
            }
            System.out.println("1. " + total);

            // 2. 스레드 4개가 25,000번씩 LongAdder 에 1을 더한다.
            LongAdder count = new LongAdder();
            List<Future<?>> adds = new ArrayList<>();
            for (int t = 0; t < 4; t++) {
                adds.add(pool.submit(() -> {
                    for (int i = 0; i < 25_000; i++) {
                        count.increment();
                    }
                }));
            }
            for (Future<?> f : adds) {
                f.get();
            }
            System.out.println("2. " + count.sum());

            // 3. 두 계좌를 동시에 조회하고 thenCombine 으로 더한다.
            CompletableFuture<Long> a =
                    CompletableFuture.supplyAsync(() -> balanceOf("110-003"), pool);
            CompletableFuture<Long> b =
                    CompletableFuture.supplyAsync(() -> balanceOf("110-005"), pool);
            System.out.println("3. " + a.thenCombine(b, Long::sum).join());

            // 4. 없는 계좌의 잔액은 exceptionally 로 0 으로 대신하고
            //    세 계좌를 더한다.
            long sum = 0;
            for (String no : new String[] {"110-001", "999-999", "110-002"}) {
                sum += CompletableFuture.supplyAsync(() -> balanceOf(no), pool)
                        .exceptionally(e -> 0L)
                        .join();
            }
            System.out.println("4. " + sum);
        } finally {
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }

        // 5. 기본 1개, 최대 2개, 대기열 1칸인 풀에 끝나지 않는 작업 4건을 맡긴다.
        ThreadPoolExecutor small = new ThreadPoolExecutor(
                1, 2, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1));
        CountDownLatch release = new CountDownLatch(1);
        for (int i = 1; i <= 4; i++) {
            try {
                small.execute(() -> {
                    try {
                        release.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            } catch (RejectedExecutionException e) {
                System.out.println("5. 거부된 작업: " + i);
            }
        }
        release.countDown();
        small.shutdown();
        small.awaitTermination(5, TimeUnit.SECONDS);
    }
}
