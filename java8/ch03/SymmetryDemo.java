import java.util.Objects;

// 하위 클래스가 필드를 더하고 equals 를 다시 정의하면 a.equals(b) 와 b.equals(a) 가 달라진다.
public class SymmetryDemo {

    static class Account {
        final String no;

        Account(String no) {
            this.no = no;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Account)) {
                return false;
            }
            return no.equals(((Account) o).no);
        }

        @Override
        public int hashCode() {
            return no.hashCode();
        }
    }

    static class VipAccount extends Account {
        final String grade;

        VipAccount(String no, String grade) {
            super(no);
            this.grade = grade;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof VipAccount)) {
                return false;
            }
            VipAccount other = (VipAccount) o;
            return no.equals(other.no) && grade.equals(other.grade);
        }

        @Override
        public int hashCode() {
            return Objects.hash(no, grade);
        }
    }

    public static void main(String[] args) {
        Account account = new Account("110-001");
        Account vip = new VipAccount("110-001", "GOLD");

        System.out.println("account.equals(vip): " + account.equals(vip));
        System.out.println("vip.equals(account): " + vip.equals(account));
    }
}
