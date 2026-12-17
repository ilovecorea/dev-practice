import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

// 연습 문제의 풀이. 출력은 스레드가 실행되는 순서와 상관없이 늘 같다.
public class ExerciseAnswer {

    // 1. 합계를 필드가 아니라 지역 변수에 둔 서비스
    static class InterestService {
        long sum(long[] amounts) {
            long total = 0;
            for (long a : amounts) {
                total += a;
                Thread.yield();
            }
            return total;
        }
    }

    // 2. 사용자를 ThreadLocal 에 넣고 finally 에서 지운다.
    static final ThreadLocal<String> USER = new ThreadLocal<>();

    static String handle(String user) {
        if (user != null) {
            USER.set(user);
        }
        try {
            return String.valueOf(USER.get());
        } finally {
            USER.remove();
        }
    }

    // 5. 닫힐 때 이름을 출력하는 자원
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            System.out.println("   " + name + " 닫힘");
        }
    }

    static final Logger LOG = Logger.getLogger("exercise");
    static int built;

    static String describe(int i) {
        built++;
        return "거래 " + i;
    }

    public static void main(String[] args) throws Exception {
        // 1. 서비스 객체 하나를 스레드 8개가 함께 호출한다.
        //    합계는 늘 10000 이어야 한다.
        ExecutorService pool = Executors.newFixedThreadPool(8);
        InterestService service = new InterestService();
        long[] amounts = new long[1000];
        Arrays.fill(amounts, 10);
        List<Future<Long>> results = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            results.add(pool.submit(() -> service.sum(amounts)));
        }
        int wrong = 0;
        for (Future<Long> f : results) {
            if (f.get() != 10000) {
                wrong++;
            }
        }
        System.out.println("1. 틀린 결과 " + wrong + "건");

        // 2. 스레드 하나짜리 풀에서 요청 세 건을 차례로 처리한다.
        ExecutorService single = Executors.newSingleThreadExecutor();
        List<String> users = new ArrayList<>();
        for (String user : new String[] {"kim", null, "lee"}) {
            users.add(single.submit(() -> handle(user)).get());
        }
        single.shutdown();
        System.out.println("2. " + users);

        // 3. 스레드 4개가 서로 다른 키 5,000개씩을 한 맵에 넣는다.
        Map<Integer, Integer> map = new ConcurrentHashMap<>();
        List<Future<?>> puts = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            int base = t * 5_000;
            puts.add(pool.submit(() -> {
                for (int i = 0; i < 5_000; i++) {
                    map.put(base + i, i);
                }
            }));
        }
        for (Future<?> f : puts) {
            f.get();
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("3. " + map.size());

        // 4. 로그 수준이 INFO 일 때 fine(Supplier) 로 1,000번 남긴다.
        LOG.setLevel(Level.INFO);
        for (int i = 0; i < 1000; i++) {
            int x = i;
            LOG.fine(() -> describe(x));
        }
        System.out.println("4. 메시지 " + built + "번 생성");

        // 5. 자원 두 개를 한 try 괄호에서 연다.
        System.out.println("5. 닫는 순서");
        try (Res a = new Res("파일"); Res b = new Res("DB 연결")) {
            System.out.println("   작업");
        }
    }
}
