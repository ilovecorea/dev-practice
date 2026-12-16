import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

// 제네릭 클래스(Result)와 제네릭 메서드(firstOrDefault)를 사용한다.
public class GenericDemo {

    static <T> T firstOrDefault(List<T> list, T defaultValue) {
        return list.isEmpty() ? defaultValue : list.get(0);
    }

    static Result<BigDecimal> findBalance(String accountNo) {
        if (accountNo.startsWith("110")) {
            return Result.success(new BigDecimal("150000"));
        }
        return Result.failure("E404");
    }

    public static void main(String[] args) {
        Result<BigDecimal> found = findBalance("110-001");
        Result<BigDecimal> missing = findBalance("999-001");
        System.out.println(found + ", " + missing);

        BigDecimal balance = found.getValue();          // 형 변환 없이 BigDecimal 로 받는다
        System.out.println("잔액 + 1000 = " + balance.add(new BigDecimal("1000")));

        String first = firstOrDefault(Arrays.asList("110-001", "110-002"), "없음");
        Integer none = firstOrDefault(Arrays.asList(), -1);
        System.out.println(first + ", " + none);
    }
}
