import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

// 중급 12편 "synchronized와 고정 현상" 절. 글에 실린 코드 그대로다.
// 캐리어 스레드를 2개로 줄여 실행한다. Java 21에서는 -Djdk.tracePinnedThreads=short 로 고정된 위치도 출력한다.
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
