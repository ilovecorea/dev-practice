import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// orTimeout, completeOnTimeout, failedFuture (Java 9) 를 Java 8 코드로 대체한다.
public class CfMissingDemo {

    static final ScheduledExecutorService TIMER =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "cf-timer");
                t.setDaemon(true);
                return t;
            });

    // orTimeout 대신: 제한 시간이 지나면 TimeoutException 으로 끝낸다.
    static <T> CompletableFuture<T> orTimeout(CompletableFuture<T> future,
            long timeout, TimeUnit unit) {
        TIMER.schedule(() -> future.completeExceptionally(new TimeoutException()),
                timeout, unit);
        return future;
    }

    // completeOnTimeout 대신: 제한 시간이 지나면 기본값으로 끝낸다.
    static <T> CompletableFuture<T> completeOnTimeout(CompletableFuture<T> future,
            T value, long timeout, TimeUnit unit) {
        TIMER.schedule(() -> future.complete(value), timeout, unit);
        return future;
    }

    // failedFuture 대신
    static <T> CompletableFuture<T> failedFuture(Throwable e) {
        CompletableFuture<T> future = new CompletableFuture<>();
        future.completeExceptionally(e);
        return future;
    }

    static long slow() {
        try {
            Thread.sleep(3_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 1L;
    }

    public static void main(String[] args) throws Exception {
        try {
            orTimeout(CompletableFuture.supplyAsync(CfMissingDemo::slow),
                    300, TimeUnit.MILLISECONDS).get();
        } catch (ExecutionException e) {
            System.out.println("orTimeout: "
                    + e.getCause().getClass().getSimpleName());
        }

        long value = completeOnTimeout(
                CompletableFuture.supplyAsync(CfMissingDemo::slow),
                -1L, 300, TimeUnit.MILLISECONDS).get();
        System.out.println("completeOnTimeout: " + value);

        CompletableFuture<Long> failed =
                failedFuture(new IllegalStateException("점검 중"));
        System.out.println("failedFuture: " + failed.isCompletedExceptionally());

        // get 에 제한 시간을 주는 방법은 Java 8 에도 있다.
        // 기다리는 스레드만 풀려나고 작업은 계속 실행된다.
        try {
            CompletableFuture.supplyAsync(CfMissingDemo::slow)
                    .get(300, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            System.out.println("get(300ms): TimeoutException");
        }
    }
}
