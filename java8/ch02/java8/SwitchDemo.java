// Java 8: switch 문에서 case마다 return 하거나 break 로 끝낸다.
public class SwitchDemo {

    static String label(String code) {
        switch (code) {
            case "D":
                return "입금";
            case "W":
                return "출금";
            case "T":
            case "R":
                return "이체";
            default:
                throw new IllegalArgumentException("모르는 거래 코드: " + code);
        }
    }

    static long fee(String code, long amount) {
        long fee;
        switch (code) {
            case "T":
                fee = amount >= 1_000_000L ? 1_000L : 500L;
                break;
            default:
                fee = 0L;
                break;
        }
        return fee;
    }

    public static void main(String[] args) {
        for (String code : new String[] {"D", "W", "T", "R"}) {
            System.out.println(code + " = " + label(code)
                    + ", 수수료 " + fee(code, 1_500_000L));
        }
    }
}
