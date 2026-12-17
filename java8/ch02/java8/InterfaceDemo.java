import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Comparator;

// Java 8: 인터페이스에는 default 와 static 메서드만 둘 수 있다.
public class InterfaceDemo {

    interface FeePolicy {
        long fee(long amount);

        default long feeWithTax(long amount) {
            return FeeMath.round(fee(amount) * 1.1);
        }
    }

    // 인터페이스에 private 메서드를 둘 수 없으므로,
    // 보조 메서드를 다른 클래스로 옮긴다.
    static final class FeeMath {
        private FeeMath() {}

        static long round(double value) {
            return Math.round(value / 10.0) * 10L;
        }
    }

    public static void main(String[] args) throws IOException {
        FeePolicy policy = amount -> amount / 1000;
        System.out.println("수수료 = " + policy.feeWithTax(1_234_000L));

        BufferedReader reader =
                new BufferedReader(new StringReader("110-001\n110-002"));
        // try 의 괄호 안에서 변수를 새로 선언해야 한다.
        try (BufferedReader r = reader) {
            System.out.println("첫 줄 = " + r.readLine());
        }

        // 익명 클래스에는 타입 인자를 직접 적는다.
        Comparator<String> byLength = new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        };
        System.out.println("비교 = " + byLength.compare("kim", "park"));
    }
}
