import java.util.Objects;

// record 없이 작성한 데이터 클래스.
// 필드는 모두 final 이고, 값이 같으면 같은 객체로 본다.
public final class Account {
    private final String no;
    private final String owner;
    private final long balance;

    public Account(String no, String owner, long balance) {
        this.no = Objects.requireNonNull(no, "no");
        this.owner = Objects.requireNonNull(owner, "owner");
        if (balance < 0) {
            throw new IllegalArgumentException(
                    "잔액은 0 이상이어야 합니다: " + balance);
        }
        this.balance = balance;
    }

    public String getNo() { return no; }
    public String getOwner() { return owner; }
    public long getBalance() { return balance; }

    // 값을 바꾸는 대신, 바뀐 값을 담은 새 객체를 돌려준다.
    public Account deposit(long amount) {
        return new Account(no, owner, balance + amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Account)) {
            return false;
        }
        Account other = (Account) o;
        return balance == other.balance
                && no.equals(other.no)
                && owner.equals(other.owner);
    }

    @Override
    public int hashCode() {
        return Objects.hash(no, owner, balance);
    }

    @Override
    public String toString() {
        return "Account{no=" + no + ", owner=" + owner
                + ", balance=" + balance + "}";
    }
}
