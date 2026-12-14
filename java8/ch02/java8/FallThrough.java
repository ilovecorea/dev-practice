// break 를 빠뜨리면 다음 case의 문장까지 실행된다.
public class FallThrough {

    static long fee(String code) {
        long fee = 0L;
        switch (code) {
            case "T":
                fee = 500L;
                // break 가 없다.
            default:
                fee = 0L;
        }
        return fee;
    }

    public static void main(String[] args) {
        System.out.println("이체 수수료 = " + fee("T"));
    }
}
