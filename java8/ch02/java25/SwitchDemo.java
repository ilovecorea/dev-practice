// Java 14의 switch 식: 값을 돌려주고, 화살표 꼴은 다음 case로 넘어가지 않는다.
public class SwitchDemo {

    static String label(String code) {
        return switch (code) {
            case "D" -> "입금";
            case "W" -> "출금";
            case "T", "R" -> "이체";
            default -> throw new IllegalArgumentException(
                    "모르는 거래 코드: " + code);
        };
    }

    static long fee(String code, long amount) {
        return switch (code) {
            case "T" -> {
                long base = amount >= 1_000_000L ? 1_000L : 500L;
                yield base;
            }
            default -> 0L;
        };
    }

    public static void main(String[] args) {
        for (String code : new String[] {"D", "W", "T", "R"}) {
            System.out.println(code + " = " + label(code)
                    + ", 수수료 " + fee(code, 1_500_000L));
        }
    }
}
