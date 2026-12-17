// 하위 클래스가 필드를 추가하고 equals 를 재정의하면
// a.equals(b) 와 b.equals(a) 가 달라진다.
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

        // 상위 클래스의 필드(no)는 super.equals 로,
        // 추가한 필드(grade)만 직접 비교한다.
        @Override
        public boolean equals(Object o) {
            return super.equals(o) && o instanceof VipAccount
                    && grade.equals(((VipAccount) o).grade);
        }

        @Override
        public int hashCode() {
            // account.equals(vip) 가 true 이므로 해시 코드도 계좌번호로만 만든다.
            return no.hashCode();
        }
    }

    // 상대가 LooseVipAccount 가 아니면 등급을 빼고 비교한다.
    // 대칭성은 지키지만 추이성이 깨진다.
    static class LooseVipAccount extends Account {
        final String grade;

        LooseVipAccount(String no, String grade) {
            super(no);
            this.grade = grade;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof LooseVipAccount)) {
                return super.equals(o);
            }
            return super.equals(o) && grade.equals(((LooseVipAccount) o).grade);
        }

        @Override
        public int hashCode() {
            return no.hashCode();
        }
    }

    public static void main(String[] args) {
        Account account = new Account("110-001");
        Account vip = new VipAccount("110-001", "GOLD");

        System.out.println("account.equals(vip): " + account.equals(vip));
        System.out.println("vip.equals(account): " + vip.equals(account));

        Account gold = new LooseVipAccount("110-001", "GOLD");
        Account silver = new LooseVipAccount("110-001", "SILVER");
        System.out.println("gold.equals(account): " + gold.equals(account));
        System.out.println("account.equals(silver): " + account.equals(silver));
        System.out.println("gold.equals(silver): " + gold.equals(silver));
    }
}
