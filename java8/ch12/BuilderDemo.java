// 선택 값까지 생성자로 받는 클래스와 빌더로 같은 이체 요청을 만든다.
public class BuilderDemo {

    // 나쁜 코드: 필수 값과 선택 값을 모두 생성자로 받는다.
    static class LooseTransfer {
        final String fromAccount;
        final String toAccount;
        final long amount;
        final String memo;
        final boolean notifySms;

        LooseTransfer(String fromAccount, String toAccount, long amount,
                String memo, boolean notifySms) {
            this.fromAccount = fromAccount;
            this.toAccount = toAccount;
            this.amount = amount;
            this.memo = memo;
            this.notifySms = notifySms;
        }

        @Override
        public String toString() {
            return fromAccount + " -> " + toAccount + " "
                    + String.format("%,d원", amount)
                    + " 메모=" + memo + " 문자=" + notifySms;
        }
    }

    public static void main(String[] args) {
        // 입금 계좌와 메모의 자리를 바꿔 넘겼는데도 컴파일된다.
        System.out.println("나쁜 코드: "
                + new LooseTransfer("110-001", "월세", 50000, "110-002", true));

        TransferCommand cmd = TransferCommand
                .builder("110-001", "110-002", Money.won(50000))
                .memo("월세")
                .notifySms(true)
                .build();
        System.out.println("고친 코드: " + cmd);
        System.out.println("선택 값 생략: " + TransferCommand
                .builder("110-001", "110-003", Money.won(1000)).build());

        try {
            TransferCommand.builder("110-001", "110-001", Money.won(1000)).build();
        } catch (IllegalStateException e) {
            System.out.println("build 실패: " + e.getMessage());
        }
    }
}
