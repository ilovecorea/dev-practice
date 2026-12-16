// 정적 팩터리 메서드와 빌더로 객체를 만든다.
public class CreationDemo {

    public static void main(String[] args) {
        Money a = Money.won(30000);
        Money b = Money.parse("1,500");
        System.out.println(a + " + " + b + " = " + a.plus(b));
        System.out.println("won(0) == ZERO : " + (Money.won(0) == Money.ZERO));

        TransferCommand cmd = TransferCommand.builder("110-001", "110-002", Money.won(50000))
                .memo("월세")
                .notifySms(true)
                .build();
        System.out.println(cmd);

        try {
            TransferCommand.builder("110-001", "110-001", Money.won(1000)).build();
        } catch (IllegalStateException e) {
            System.out.println("build 실패: " + e.getMessage());
        }
        try {
            Money.won(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("won 실패: " + e.getMessage());
        }
    }
}
