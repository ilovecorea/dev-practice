import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Java 8: 지역 변수의 타입을 직접 적는다. 오른쪽의 <> 는 Java 7부터 쓸 수 있다.
public class VarDemo {
    public static void main(String[] args) {
        Map<String, Long> balances = new HashMap<>();
        balances.put("110-001", 50_000L);
        balances.put("110-002", 120_000L);

        List<String> accountNumbers = new ArrayList<>(balances.keySet());
        accountNumbers.sort(null);

        long total = 0L;
        for (String no : accountNumbers) {
            total += balances.get(no);
            System.out.println(no + " = " + balances.get(no));
        }
        System.out.println("합계 = " + total);
    }
}
