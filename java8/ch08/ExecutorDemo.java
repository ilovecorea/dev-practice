import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// 스레드 풀에 작업을 맡기고 Future 로 결과를 받는다.
public class ExecutorDemo {

    static long balanceOf(String accountNo) throws InterruptedException {
        Thread.sleep(200);   // 조회에 0.2초가 걸린다고 가정한다.
        return accountNo.hashCode() % 10 * 10_000L;
    }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            // 1. submit 은 바로 돌아오고, 결과는 Future.get 으로 받는다.
            long start = System.currentTimeMillis();
            List<Future<Long>> futures = new ArrayList<>();
            for (String no : new String[] {"110-001", "110-002", "110-003"}) {
                Callable<Long> task = () -> balanceOf(no);
                futures.add(pool.submit(task));
            }
            long total = 0;
            for (Future<Long> future : futures) {
                total += future.get();   // 결과가 나올 때까지 기다린다.
            }
            long elapsed = System.currentTimeMillis() - start;
            System.out.println("1. 3건 합계 " + total
                    + ", 1초 안에 끝남 " + (elapsed < 1000)
                    + ", 0.6초 안에 끝남 " + (elapsed < 600));

            // 2. 작업 안의 예외는 get 에서 ExecutionException 으로 감싸져 나온다.
            Future<Long> failed = pool.submit(() -> {
                if (true) {
                    throw new IllegalStateException("없는 계좌");
                }
                return 0L;
            });
            try {
                failed.get();
            } catch (ExecutionException e) {
                System.out.println("2. ExecutionException, 원인 " + e.getCause());
            }

            // 3. 제한 시간을 넘으면 TimeoutException.
            //    작업은 cancel 로 중단을 요청한다.
            Future<Long> slow = pool.submit(() -> {
                Thread.sleep(5_000);
                return 1L;
            });
            try {
                slow.get(300, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                System.out.println("3. TimeoutException, cancel "
                        + slow.cancel(true)
                        + ", isCancelled " + slow.isCancelled());
            }

            // 4. execute 는 결과를 받지 않는 작업을 맡긴다.
            //    Future 를 반환하지 않는다.
            pool.execute(() -> System.out.println("4. 실행 스레드 "
                    + Thread.currentThread().getName()
                            .replaceAll("pool-\\d+", "pool-N")));
        } finally {
            // 5. 풀을 닫지 않으면 JVM 이 끝나지 않는다.
            pool.shutdown();
            boolean done = pool.awaitTermination(5, TimeUnit.SECONDS);
            System.out.println("5. 종료 " + done);
        }
    }
}
