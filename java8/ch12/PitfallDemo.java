import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// 컴파일은 되지만 결과가 틀리는 코드
public class PitfallDemo {

    public static void main(String[] args) {
        // 1. Integer 를 == 로 비교한다
        Integer a = 127, b = 127, c = 128, d = 128;
        System.out.println("127 == 127 : " + (a == b) + ", 128 == 128 : " + (c == d) + ", equals : " + c.equals(d));

        // 2. Long 과 Integer 를 equals 로 비교한다
        Long amount = 1000L;
        System.out.println("Long.equals(Integer) : " + amount.equals(1000) + ", Long.equals(Long) : " + amount.equals(1000L));

        // 3. List<Integer> 에서 값을 지운다
        List<Integer> seqs = new ArrayList<>(Arrays.asList(10, 20, 30));
        seqs.remove(1);                              // 1번 위치의 값을 지운다
        System.out.println("remove(1) 뒤 : " + seqs);
        seqs.remove(Integer.valueOf(10));            // 값이 10인 요소를 지운다
        System.out.println("remove(Integer.valueOf(10)) 뒤 : " + seqs);

        // 4. double 로 BigDecimal 을 만든다
        System.out.println("new BigDecimal(0.1) : " + new BigDecimal(0.1));
        System.out.println("BigDecimal.valueOf(0.1) : " + BigDecimal.valueOf(0.1));

        // 5. int 끼리 곱한 결과를 long 에 넣는다
        int unitPrice = 50_000, count = 50_000;
        long wrong = unitPrice * count;
        long right = (long) unitPrice * count;
        System.out.println("int 곱 : " + wrong + ", long 곱 : " + right);

        // 6. 음수를 나눈 나머지와 Math.abs
        System.out.println("-7 % 3 : " + (-7 % 3) + ", Math.abs(Integer.MIN_VALUE) : " + Math.abs(Integer.MIN_VALUE));

        // 7. split 은 끝의 빈 항목을 버린다
        String row = "110-001|김민수||";
        System.out.println("split : " + row.split("\\|").length + "개, split(-1) : " + row.split("\\|", -1).length + "개");

        // 8. 삼항 연산자에서 null 인 Long 을 언박싱한다
        Long fee = null;
        try {
            long charged = true ? fee : 0L;
            System.out.println(charged);
        } catch (NullPointerException e) {
            System.out.println("삼항 연산자 : NullPointerException");
        }
    }
}
