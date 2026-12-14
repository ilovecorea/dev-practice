import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 진단 도구로 볼 상태를 일부러 만든다: 교착 상태, CPU를 쓰는 스레드, 쉬는 풀, 계속 남는 객체.
public class DiagDemo {

    static class Account {
        final String no;
        final byte[] memo = new byte[1024];

        Account(String no) {
            this.no = no;
        }
    }

    static final List<Account> CACHE = new ArrayList<>();
    static final Object LOCK_A = new Object();
    static final Object LOCK_B = new Object();

    public static void main(String[] args) throws Exception {
        // 1. 두 스레드가 잠금을 반대 순서로 잡아 교착 상태가 된다.
        new Thread(() -> lockInOrder(LOCK_A, LOCK_B), "transfer-1").start();
        new Thread(() -> lockInOrder(LOCK_B, LOCK_A), "transfer-2").start();

        // 2. 끝나지 않는 계산으로 CPU를 쓴다.
        Thread busy = new Thread(() -> {
            long n = 0;
            while (true) {
                n += System.nanoTime() % 7;
            }
        }, "busy-calc");
        busy.setDaemon(true);
        busy.start();

        // 3. 작업이 없어 쉬는 스레드 풀.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        pool.submit(() -> { });
        pool.submit(() -> { });

        // 4. 0.1초마다 객체 100개를 만들어 리스트에 남긴다.
        System.out.println("시작");
        int seq = 0;
        while (true) {
            for (int i = 0; i < 100; i++) {
                CACHE.add(new Account("110-" + (seq++)));
            }
            Thread.sleep(100);
        }
    }

    static void lockInOrder(Object first, Object second) {
        synchronized (first) {
            sleep(200);
            synchronized (second) {
                System.out.println("실행되지 않는 줄");
            }
        }
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
