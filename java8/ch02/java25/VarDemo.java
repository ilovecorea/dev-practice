import java.util.ArrayList;
import java.util.HashMap;

// Java 10의 var: 지역 변수의 타입을 컴파일러가 추론한다.
public class VarDemo {
    public static void main(String[] args) {
        var balances = new HashMap<String, Long>();
        balances.put("110-001", 50_000L);
        balances.put("110-002", 120_000L);

        var accountNumbers = new ArrayList<String>(balances.keySet());
        accountNumbers.sort(null);

        var total = 0L;
        for (var no : accountNumbers) {
            total += balances.get(no);
            System.out.println(no + " = " + balances.get(no));
        }
        System.out.println("합계 = " + total);
    }
}
