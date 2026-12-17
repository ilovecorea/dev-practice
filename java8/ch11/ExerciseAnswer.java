import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// 연습 문제의 풀이
public class ExerciseAnswer {

    // 1. 목록의 마지막 값, 비어 있으면 기본값
    static <T> T lastOrDefault(List<T> list, T defaultValue) {
        return list.isEmpty() ? defaultValue : list.get(list.size() - 1);
    }

    // 2. Integer 목록과 Long 목록을 모두 받아 합을 구한다(읽기만 한다).
    static long sum(List<? extends Number> numbers) {
        long total = 0;
        for (Number n : numbers) {
            total += n.longValue();
        }
        return total;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("1. "
                + lastOrDefault(Arrays.asList("110-001", "110-002"), "없음")
                + ", " + lastOrDefault(Arrays.asList(), -1));

        System.out.println("2. " + sum(Arrays.asList(10, 20, 30))
                + ", " + sum(Arrays.asList(1000L, 2000L)));

        // 3. 코드 값 04 를 상수로 바꿔 이름과 부호를 붙인 금액을 출력한다.
        TxType type = TxType.fromCode("04");
        System.out.println("3. " + type.label() + " "
                + type.signed(new BigDecimal("5000")));

        // 4. 거래 구분별 금액 합계
        String[][] rows = {
                {"01", "30000"}, {"02", "10000"}, {"03", "5000"}, {"01", "2000"} };
        Map<TxType, BigDecimal> totals = new EnumMap<>(TxType.class);
        for (String[] row : rows) {
            totals.merge(TxType.fromCode(row[0]), new BigDecimal(row[1]),
                    BigDecimal::add);
        }
        System.out.println("4. " + totals);

        // 5. @FixedLength 가 붙은 필드의 길이 합계
        int length = 0;
        for (Field f : TransferRequest.class.getDeclaredFields()) {
            FixedLength fixed = f.getAnnotation(FixedLength.class);
            if (fixed != null) {
                length += fixed.value();
            }
        }
        System.out.println("5. " + length);
    }
}
