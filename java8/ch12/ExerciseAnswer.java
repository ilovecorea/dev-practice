import java.math.BigDecimal;

// 연습 문제의 풀이
public class ExerciseAnswer {

    static long parseAmount(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new BizException("E201", "금액 형식 오류: " + text, e);
        }
    }

    public static void main(String[] args) {
        // 1. 거래번호 두 개가 같은지 비교한다
        Long a = 1000L, b = 1000L;
        System.out.println("1. " + a.equals(b));

        // 2. 끝의 빈 항목까지 세어 나눈다
        String row = "20261217|110-001|50000||";
        System.out.println("2. " + row.split("\\|", -1).length);

        // 3. 일 한도 300만 원으로 1,000일 동안의 한도 합계를 구한다
        int dailyLimit = 3_000_000, days = 1_000;
        System.out.println("3. " + (long) dailyLimit * days);

        // 4. 0.1 과 0.2 를 BigDecimal 로 더한다
        System.out.println("4. "
                + BigDecimal.valueOf(0.1).add(BigDecimal.valueOf(0.2)));

        // 5. 숫자가 아닌 금액을 BizException 으로 바꿔 던지고
        //    원인 예외의 클래스를 출력한다
        try {
            parseAmount("5만원");
        } catch (BizException e) {
            System.out.println("5. " + e.getCode() + " "
                    + e.getCause().getClass().getSimpleName());
        }
    }
}
