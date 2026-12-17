import java.util.Objects;

// Java 8: record 가 만들어 주던 것을 클래스에 직접 작성한다.
public class RecordDemo {

    static final class Account {
        private final String no;
        private final String owner;
        private final long balance;

        Account(String no, String owner, long balance) {
            if (balance < 0) {
                throw new IllegalArgumentException(
                        "잔액은 0 이상이어야 합니다: " + balance);
            }
            this.no = no;
            this.owner = owner;
            this.balance = balance;
        }

        String no() { return no; }
        String owner() { return owner; }
        long balance() { return balance; }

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
                    && Objects.equals(no, other.no)
                    && Objects.equals(owner, other.owner);
        }

        @Override
        public int hashCode() {
            return Objects.hash(no, owner, balance);
        }

        @Override
        public String toString() {
            return "Account[no=" + no + ", owner=" + owner
                    + ", balance=" + balance + "]";
        }
    }

    public static void main(String[] args) {
        Account a = new Account("110-001", "kim", 50_000L);
        Account b = new Account("110-001", "kim", 50_000L);
        System.out.println(a);
        System.out.println("a.equals(b) = " + a.equals(b));
        System.out.println("해시 같음 = " + (a.hashCode() == b.hashCode()));
        System.out.println("owner = " + a.owner());
    }
}
