import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

// 반복할 때마다 비용이 드는 코드 네 가지를 고친 코드와 시간으로 비교한다.
public class PerfDemo {

    static final Logger LOG = Logger.getLogger("perf");
    static final Pattern ACCOUNT = Pattern.compile("\\d{3}-\\d{3}");
    static int built;

    static String describe(int i) {
        built++;
        return String.format("거래 %d 처리, 잔액 %,d원", i, i * 1000L);
    }

    static long time(Runnable r) {
        long start = System.nanoTime();
        r.run();
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) {
        LOG.setLevel(Level.INFO);                  // FINE 로그는 출력하지 않는다
        int n = 20_000;

        // 1. 반복문 안에서 + 로 문자열을 이어 붙인다
        long concat = time(() -> {
            String s = "";
            for (int i = 0; i < n; i++) {
                s += "0";
            }
        });
        long builder = time(() -> {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                sb.append("0");
            }
            sb.toString();
        });
        System.out.println("문자열 +=: " + concat + "ms, StringBuilder: "
                + builder + "ms");

        // 2. 출력하지 않을 로그의 메시지를 만든다
        built = 0;
        for (int i = 0; i < n; i++) {
            LOG.fine(describe(i));                 // 메시지를 먼저 만든다
        }
        System.out.println("fine(String): 메시지 " + built + "번 생성");
        built = 0;
        for (int i = 0; i < n; i++) {
            int x = i;
            LOG.fine(() -> describe(x));           // 출력할 때만 만든다(Java 8)
        }
        System.out.println("fine(Supplier): 메시지 " + built + "번 생성");

        // 3. 정규식을 반복문 안에서 컴파일한다
        long matches = time(() -> {
            for (int i = 0; i < n * 10; i++) {
                "110-001".matches("\\d{3}-\\d{3}");
            }
        });
        long compiled = time(() -> {
            for (int i = 0; i < n * 10; i++) {
                ACCOUNT.matcher("110-001").matches();
            }
        });
        System.out.println("String.matches: " + matches
                + "ms, 미리 컴파일한 Pattern: " + compiled + "ms");

        // 4. Long 객체로 합계를 더한다
        long boxed = time(() -> {
            Long sum = 0L;
            for (int i = 0; i < n * 100; i++) {
                sum += i;
            }
        });
        long primitive = time(() -> {
            long sum = 0L;
            for (int i = 0; i < n * 100; i++) {
                sum += i;
            }
        });
        System.out.println("Long 합계: " + boxed + "ms, long 합계: "
                + primitive + "ms");
    }
}
