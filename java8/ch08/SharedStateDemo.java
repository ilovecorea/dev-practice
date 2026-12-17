import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

// 여러 스레드가 같은 값을 바꿀 때:
// long, synchronized, AtomicLong, LongAdder, ConcurrentHashMap
public class SharedStateDemo {

    static long plain;
    static long guarded;
    static final Object LOCK = new Object();
    static final AtomicLong ATOMIC = new AtomicLong();
    static final LongAdder ADDER = new LongAdder();
    static final Map<String, Long> COUNTS = new ConcurrentHashMap<>();

    public static void main(String[] args) throws InterruptedException {
        int threads = 8;
        int loops = 100_000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int t = 0; t < threads; t++) {
            pool.execute(() -> {
                for (int i = 0; i < loops; i++) {
                    // 읽기, 더하기, 쓰기가 따로 실행된다.
                    plain++;
                    synchronized (LOCK) {
                        guarded++;
                    }
                    ATOMIC.incrementAndGet();
                    ADDER.increment();
                    // ConcurrentHashMap.merge 는 원자적으로 실행된다.
                    COUNTS.merge("D", 1L, Long::sum);
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        long expected = (long) threads * loops;
        System.out.println("기대한 값: " + expected);
        System.out.println("long++: " + (plain == expected
                ? "같음"
                : "다름(" + (plain < expected ? "작음" : "큼") + ")"));
        System.out.println("synchronized: " + guarded);
        System.out.println("AtomicLong: " + ATOMIC.get());
        System.out.println("LongAdder: " + ADDER.sum());
        System.out.println("ConcurrentHashMap: " + COUNTS.get("D"));

        // HashMap 은 null 키와 값을 허용하지만
        // ConcurrentHashMap 은 허용하지 않는다.
        Map<String, Long> hashMap = new HashMap<>();
        hashMap.put("X", null);
        try {
            COUNTS.put("X", null);
        } catch (NullPointerException e) {
            System.out.println(
                    "ConcurrentHashMap.put(k, null): NullPointerException");
        }
    }
}
