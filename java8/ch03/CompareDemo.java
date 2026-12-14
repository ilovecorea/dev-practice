import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// equals 와 compareTo 의 결과가 다르면 HashSet 과 TreeSet 의 결과가 달라진다.
public class CompareDemo {

    static final class Money implements Comparable<Money> {
        private final BigDecimal amount;

        Money(String amount) {
            // 자릿수를 맞춰 두면 2.0 과 2.00 이 같은 값이 된다.
            this.amount = new BigDecimal(amount).setScale(2);
        }

        @Override
        public int compareTo(Money other) {
            return amount.compareTo(other.amount);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Money && amount.equals(((Money) o).amount);
        }

        @Override
        public int hashCode() {
            return amount.hashCode();
        }

        @Override
        public String toString() {
            return amount.toPlainString();
        }
    }

    public static void main(String[] args) {
        BigDecimal x = new BigDecimal("2.0");
        BigDecimal y = new BigDecimal("2.00");
        System.out.println("x.equals(y)    : " + x.equals(y));
        System.out.println("x.compareTo(y) : " + x.compareTo(y));

        Set<BigDecimal> hashSet = new HashSet<>();
        hashSet.add(x);
        hashSet.add(y);
        Set<BigDecimal> treeSet = new TreeSet<>();
        treeSet.add(x);
        treeSet.add(y);
        System.out.println("HashSet 크기   : " + hashSet.size());
        System.out.println("TreeSet 크기   : " + treeSet.size());

        Money m1 = new Money("2.0");
        Money m2 = new Money("2.00");
        System.out.println("m1.equals(m2)  : " + m1.equals(m2));
        System.out.println("m1.compareTo(m2): " + m1.compareTo(m2));

        List<Account> accounts = new ArrayList<>();
        accounts.add(new Account("110-003", "park", 30_000L));
        accounts.add(new Account("110-001", "kim", 50_000L));
        accounts.add(new Account("110-002", "lee", 50_000L));

        // 정렬 기준이 여러 가지면 Comparable 대신 Comparator 를 그때그때 만든다.
        Collections.sort(accounts, Comparator.comparing(Account::getNo));
        System.out.println("계좌번호순     : " + names(accounts));
        accounts.sort(Comparator.comparingLong(Account::getBalance).reversed()
                .thenComparing(Account::getOwner));
        System.out.println("잔액 큰 순     : " + names(accounts));
    }

    private static List<String> names(List<Account> accounts) {
        List<String> names = new ArrayList<>();
        for (Account a : accounts) {
            names.add(a.getOwner());
        }
        return names;
    }
}
