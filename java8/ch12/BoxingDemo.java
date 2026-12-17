import java.util.HashMap;
import java.util.Map;

// 박싱된 숫자를 비교하거나 언박싱하는 나쁜 코드와 고친 코드
public class BoxingDemo {

    public static void main(String[] args) {
        // 1. Integer 를 == 로 비교한다
        Integer a = 127, b = 127, c = 128, d = 128;
        System.out.println("1. 나쁜 코드: 127 == 127 " + (a == b)
                + ", 128 == 128 " + (c == d));
        System.out.println("   고친 코드: 128 equals 128 " + c.equals(d));

        // 2. Long 을 int 값으로 비교하거나 찾는다
        Long productNo = 1000L;
        Map<Long, String> names = new HashMap<>();
        names.put(1000L, "보통예금");
        System.out.println("2. 나쁜 코드: equals(1000) " + productNo.equals(1000)
                + ", get(1000) " + names.get(1000));
        System.out.println("   고친 코드: equals(1000L) " + productNo.equals(1000L)
                + ", get(1000L) " + names.get(1000L));

        // 3. 삼항 연산자에서 null 인 Long 을 언박싱한다
        Long fee = null;
        boolean waived = false;
        try {
            long charged = waived ? 0L : fee;
            System.out.println(charged);
        } catch (NullPointerException e) {
            System.out.println("3. 나쁜 코드: NullPointerException");
        }
        long charged = fee == null ? 0L : fee;
        System.out.println("   고친 코드: " + charged);
    }
}
