import java.util.Arrays;
import java.util.List;

// 람다 안에서는 바깥 지역 변수의 값을 바꿀 수 없다.
public class CaptureError {
    public static void main(String[] args) {
        List<Long> amounts = Arrays.asList(30_000L, 20_000L);
        long total = 0L;
        amounts.forEach(amount -> total += amount);
        System.out.println(total);
    }
}
