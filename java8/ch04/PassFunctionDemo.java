import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

// 표준 함수형 인터페이스를 매개변수로 받으면,
// 호출하는 쪽이 동작을 바꿔 넘길 수 있다.
public class PassFunctionDemo {
    // 조건(Predicate)에 맞는 값만 고른다.
    static List<String> select(List<String> values, Predicate<String> condition) {
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (condition.test(value)) {
                result.add(value);
            }
        }
        return result;
    }

    // 값을 하나씩 바꾼다(Function).
    static List<String> convert(List<String> values,
            Function<String, String> mapper) {
        List<String> result = new ArrayList<>();
        for (String value : values) {
            result.add(mapper.apply(value));
        }
        return result;
    }

    public static void main(String[] args) {
        List<String> accounts = Arrays.asList("110-001", "220-002", "110-003");

        // select 는 그대로 두고 조건만 바꿔 넘긴다.
        System.out.println("110 계좌: "
                + select(accounts, no -> no.startsWith("110")));
        System.out.println("끝자리 3: " + select(accounts, no -> no.endsWith("3")));

        // convert 도 바꾸는 방법만 넘긴다.
        System.out.println("가림 처리: "
                + convert(accounts, no -> no.substring(0, 4) + "***"));
    }
}
