import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// 연습 문제의 풀이. 주석에 바꾸기 전의 Java 25 코드를 적었다.
public class ExerciseAnswer {

    // 3. return switch (code) { case "D", "W" -> "입출금"; case "T" -> "이체";
    //            default -> "기타"; };
    static String kind(String code) {
        switch (code) {
            case "D":
            case "W":
                return "입출금";
            case "T":
                return "이체";
            default:
                return "기타";
        }
    }

    public static void main(String[] args) {
        // 1. var codes = List.of("D", "W");
        List<String> codes = Collections.unmodifiableList(Arrays.asList("D", "W"));
        System.out.println("1. " + codes);

        // 2. 텍스트 블록 """ 계좌번호,잔액 / 110-001,50000 """
        String csv = "계좌번호,잔액\n"
                + "110-001,50000\n";
        System.out.println("2. " + csv.length());

        System.out.println("3. " + kind("W"));

        // 4. if (o instanceof String s && !s.isBlank())
        Object o = "110-001";
        if (o instanceof String && !((String) o).trim().isEmpty()) {
            String s = (String) o;
            System.out.println("4. " + s.length());
        }

        // 5. "=".repeat(5) + " " + "  합계  ".strip()
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            line.append("=");
        }
        System.out.println("5. " + line + " " + "  합계  ".trim());
    }
}
