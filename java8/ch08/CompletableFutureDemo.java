import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

// CompletableFuture 로 비동기 작업의 결과를 잇고, 합치고, 예외를 처리한다.
public class CompletableFutureDemo {

    static String threadName() {
        return Thread.currentThread().getName()
                .replaceAll("pool-\\d+", "pool-N")
                .replaceAll("worker-\\d+", "worker-N");
    }

    static long balanceOf(String accountNo) {
        sleep(200);
        if (accountNo.startsWith("999")) {
            throw new IllegalArgumentException("없는 계좌: " + accountNo);
        }
        return 30_000L;
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            // 1. supplyAsync 에 풀을 넘기지 않으면
            //    공용 풀(ForkJoinPool.commonPool)에서 실행된다.
            System.out.println("1. 풀 생략: " + CompletableFuture
                    .supplyAsync(CompletableFutureDemo::threadName).get());
            System.out.println("   풀 지정: " + CompletableFuture
                    .supplyAsync(CompletableFutureDemo::threadName, pool).get());

            // 2. thenApply 로 결과를 바꾸고,
            //    thenCompose 로 다음 비동기 작업을 잇는다.
            CompletableFuture<String> message = CompletableFuture
                    .supplyAsync(() -> balanceOf("110-001"), pool)
                    .thenApply(balance -> balance + 5_000L)
                    .thenCompose(balance -> CompletableFuture
                            .supplyAsync(() -> "잔액 " + balance, pool));
            System.out.println("2. " + message.get());

            // 3. thenCombine: 서로 의존하지 않는 두 작업의 결과를 합친다.
            long start = System.currentTimeMillis();
            CompletableFuture<Long> a =
                    CompletableFuture.supplyAsync(() -> balanceOf("110-001"), pool);
            CompletableFuture<Long> b =
                    CompletableFuture.supplyAsync(() -> balanceOf("110-002"), pool);
            long sum = a.thenCombine(b, Long::sum).get();
            System.out.println("3. 합계 " + sum + ", 0.4초 안에 끝남 "
                    + (System.currentTimeMillis() - start < 400));

            // 4. allOf: 여러 작업이 모두 끝나기를 기다린 뒤 결과를 모은다.
            List<CompletableFuture<Long>> futures = Arrays
                    .asList("110-001", "110-002", "110-003")
                    .stream()
                    .map(no -> CompletableFuture
                            .supplyAsync(() -> balanceOf(no), pool))
                    .collect(Collectors.toList());
            CompletableFuture
                    .allOf(futures.toArray(new CompletableFuture<?>[0]))
                    .join();
            System.out.println("4. " + futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList()));

            // 5. 예외: exceptionally 로 대신할 값을 정한다.
            //    람다가 받는 예외는 CompletionException 이다.
            long fallback = CompletableFuture
                    .supplyAsync(() -> balanceOf("999-999"), pool)
                    .thenApply(balance -> balance + 1L)
                    .exceptionally(e -> {
                        System.out.println("5. exceptionally 가 받은 예외: "
                                + e.getClass().getSimpleName()
                                + ", 원인 " + e.getCause().getMessage());
                        return -1L;
                    })
                    .get();
            System.out.println("   대신한 값 " + fallback);

            // 6. handle: 정상 결과와 예외를 한 곳에서 처리한다.
            String handled = CompletableFuture
                    .supplyAsync(() -> balanceOf("999-999"), pool)
                    .handle((balance, e) -> e == null ? "정상 " + balance : "실패")
                    .get();
            System.out.println("6. handle: " + handled);

            // 7. 예외를 처리하지 않으면 get 은 ExecutionException,
            //    join 은 CompletionException 을 던진다.
            CompletableFuture<Long> failed =
                    CompletableFuture.supplyAsync(() -> balanceOf("999-999"), pool);
            try {
                failed.get();
            } catch (ExecutionException e) {
                System.out.println("7. get: ExecutionException, 원인 "
                        + e.getCause().getClass().getSimpleName());
            }
            try {
                failed.join();
            } catch (CompletionException e) {
                System.out.println("   join: CompletionException, 원인 "
                        + e.getCause().getClass().getSimpleName());
            }
        } finally {
            pool.shutdown();
        }
    }
}
