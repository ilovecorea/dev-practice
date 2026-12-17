import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

// 여러 스레드가 HashMap 에 함께 넣으면 예외 없이 값이 사라진다.
public class SharedMapDemo {

    static int fill(Map<Integer, Integer> map) throws InterruptedException {
        int threads = 8, perThread = 10_000;
        CountDownLatch start = new CountDownLatch(1);
        Thread[] workers = new Thread[threads];
        for (int t = 0; t < threads; t++) {
            int base = t * perThread;
            workers[t] = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    return;
                }
                for (int i = 0; i < perThread; i++) {
                    map.put(base + i, i);          // 스레드마다 다른 키를 넣는다
                }
            });
            workers[t].start();
        }
        start.countDown();
        for (Thread w : workers) {
            w.join();
        }
        return map.size();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("HashMap 크기 = " + fill(new HashMap<>())
                + " (기대 80000)");
        System.out.println("ConcurrentHashMap 크기 = "
                + fill(new ConcurrentHashMap<>()) + " (기대 80000)");
    }
}
