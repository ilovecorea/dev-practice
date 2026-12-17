import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Comparator;

// Java 9의 작은 문법 개선(JEP 213): 인터페이스의 private 메서드,
// try 의 기존 변수, 익명 클래스의 <>
public class InterfaceDemo {

    interface FeePolicy {
        long fee(long amount);

        default long feeWithTax(long amount) {
            return round(fee(amount) * 1.1);
        }

        private long round(double value) {
            return Math.round(value / 10.0) * 10L;
        }
    }

    public static void main(String[] args) throws IOException {
        FeePolicy policy = amount -> amount / 1000;
        System.out.println("수수료 = " + policy.feeWithTax(1_234_000L));

        BufferedReader reader =
                new BufferedReader(new StringReader("110-001\n110-002"));
        try (reader) {
            System.out.println("첫 줄 = " + reader.readLine());
        }

        Comparator<String> byLength = new Comparator<>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        };
        System.out.println("비교 = " + byLength.compare("kim", "park"));
    }
}
