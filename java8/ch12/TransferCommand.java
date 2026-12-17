// 이체 요청 값. 필수 값은 빌더의 생성자로, 선택 값은 메서드로 받고
// build 에서 한 번에 검사한다.
public final class TransferCommand {

    private final String fromAccount;
    private final String toAccount;
    private final Money amount;
    private final String memo;
    private final boolean notifySms;

    private TransferCommand(Builder b) {
        this.fromAccount = b.fromAccount;
        this.toAccount = b.toAccount;
        this.amount = b.amount;
        this.memo = b.memo;
        this.notifySms = b.notifySms;
    }

    public static Builder builder(String fromAccount, String toAccount,
            Money amount) {
        return new Builder(fromAccount, toAccount, amount);
    }

    @Override
    public String toString() {
        return fromAccount + " -> " + toAccount + " " + amount
                + " 메모=" + memo + " 문자=" + notifySms;
    }

    public static final class Builder {
        private final String fromAccount;
        private final String toAccount;
        private final Money amount;
        private String memo = "";
        private boolean notifySms;

        private Builder(String fromAccount, String toAccount, Money amount) {
            this.fromAccount = fromAccount;
            this.toAccount = toAccount;
            this.amount = amount;
        }

        public Builder memo(String memo) {
            this.memo = memo;
            return this;
        }

        public Builder notifySms(boolean notifySms) {
            this.notifySms = notifySms;
            return this;
        }

        public TransferCommand build() {
            if (fromAccount.equals(toAccount)) {
                throw new IllegalStateException(
                        "출금 계좌와 입금 계좌가 같습니다: " + fromAccount);
            }
            if (memo.length() > 20) {
                throw new IllegalStateException(
                        "메모는 20자 이하입니다: " + memo.length());
            }
            return new TransferCommand(this);
        }
    }
}
