import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

// ThreadPoolExecutor 를 직접 만들어 스레드 수, 대기열, 거부 정책을 확인한다.
public class PoolSizeDemo {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger seq = new AtomicInteger();
        ThreadFactory factory =
                r -> new Thread(r, "tx-worker-" + seq.incrementAndGet());

        // 기본 2개, 최대 4개, 대기열 2칸
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                2, 4, 30, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(2), factory,
                new ThreadPoolExecutor.AbortPolicy());

        CountDownLatch release = new CountDownLatch(1);
        Runnable blocking = () -> {
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        for (int i = 1; i <= 7; i++) {
            try {
                pool.execute(blocking);
                System.out.println("작업 " + i + ": 스레드 " + pool.getPoolSize()
                        + "개, 대기열 " + pool.getQueue().size() + "건");
            } catch (RejectedExecutionException e) {
                System.out.println("작업 " + i + ": RejectedExecutionException");
            }
        }

        release.countDown();
        pool.shutdown();
        System.out.println("종료 " + pool.awaitTermination(5, TimeUnit.SECONDS)
                + ", 완료한 작업 " + pool.getCompletedTaskCount() + "건");
    }
}
