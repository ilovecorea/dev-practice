import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

// 하나만 만들어 여러 요청이 함께 쓰는 서비스 객체에 계산 중인 값을 필드로 두면,
// 다른 요청의 값과 섞인다.
public class SingletonFieldDemo {

    static class FeeService {
        private long total;                       // 요청마다 다른 값을 필드에 둔다

        long sum(long[] fees) {
            total = 0;
            for (long fee : fees) {
                total += fee;
                // 다른 스레드가 끼어들 틈을 만든다
                Thread.yield();
            }
            return total;
        }
    }

    static class SafeFeeService {
        long sum(long[] fees) {
            // 지역 변수는 스레드마다 따로 있다
            long total = 0;
            for (long fee : fees) {
                total += fee;
                Thread.yield();
            }
            return total;
        }
    }

    public static void main(String[] args) throws Exception {
        FeeService shared = new FeeService();
        SafeFeeService safe = new SafeFeeService();
        long[] fees = new long[1000];
        java.util.Arrays.fill(fees, 10);          // 합계는 늘 10000 이어야 한다

        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<Long>> a = new ArrayList<>();
        List<Future<Long>> b = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            a.add(pool.submit(() -> shared.sum(fees)));
            b.add(pool.submit(() -> safe.sum(fees)));
        }
        int wrongA = 0, wrongB = 0;
        for (Future<Long> f : a) if (f.get() != 10000) wrongA++;
        for (Future<Long> f : b) if (f.get() != 10000) wrongB++;
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("필드에 둔 서비스: 8건 가운데 틀린 결과 "
                + wrongA + "건");
        System.out.println("지역 변수 서비스: 8건 가운데 틀린 결과 "
                + wrongB + "건");
    }
}
