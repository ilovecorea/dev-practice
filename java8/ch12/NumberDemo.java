import java.math.BigDecimal;

// 금액 계산과 나머지 계산의 나쁜 코드와 고친 코드
public class NumberDemo {

    public static void main(String[] args) {
        // 4. double 로 BigDecimal 을 만든다
        System.out.println("4. 나쁜 코드: " + new BigDecimal(0.1));
        System.out.println("   고친 코드: " + BigDecimal.valueOf(0.1)
                + ", " + new BigDecimal("0.1"));

        // 5. int 끼리 곱한 결과를 long 에 넣는다
        int unitPrice = 50_000, count = 50_000;
        long wrong = unitPrice * count;
        System.out.println("5. 나쁜 코드: " + wrong);
        System.out.println("   고친 코드: " + (long) unitPrice * count);
        try {
            Math.multiplyExact(unitPrice, count);
        } catch (ArithmeticException e) {
            System.out.println("   multiplyExact: ArithmeticException "
                    + e.getMessage());
        }

        // 6. 해시 값을 나눈 나머지로 배열 위치를 구한다
        int hash = Integer.MIN_VALUE;
        System.out.println("6. 나쁜 코드: -7 % 3 = " + (-7 % 3)
                + ", Math.abs(hash) % 3 = " + Math.abs(hash) % 3);
        System.out.println("   고친 코드: floorMod(-7, 3) = " + Math.floorMod(-7, 3)
                + ", floorMod(hash, 3) = " + Math.floorMod(hash, 3));
    }
}
