import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

// Comparator 의 static 메서드와 default 메서드로 정렬 기준을 조합한다.
public class ComparatorDemo {

    static final class Account {
        private final String owner;
        private final long balance;

        Account(String owner, long balance) {
            this.owner = owner;
            this.balance = balance;
        }

        String getOwner() { return owner; }
        long getBalance() { return balance; }

        @Override
        public String toString() { return owner + "(" + balance + ")"; }
    }

    // 리스트를 복사해 정렬한다. 원본은 그대로 둔다.
    static <T> List<T> sorted(List<T> list, Comparator<T> comparator) {
        List<T> copy = new ArrayList<>(list);
        copy.sort(comparator);
        return copy;
    }

    public static void main(String[] args) {
        List<Account> accounts = Arrays.asList(
                new Account("park", 30_000L),
                new Account("kim", 50_000L),
                new Account("lee", 50_000L),
                new Account("choi", 0L));
        System.out.println("원본                       " + accounts);

        // 1. 잔액 오름차순
        Comparator<Account> byBalance =
                Comparator.comparingLong(Account::getBalance);
        System.out.println("1. 잔액                    "
                + sorted(accounts, byBalance));

        // 2. 잔액 내림차순, 잔액이 같으면 이름순: 잔액 기준에만 reversed 를 붙인다.
        Comparator<Account> right = byBalance.reversed()
                .thenComparing(Account::getOwner);
        System.out.println("2. 잔액 역순, 이름순       " + sorted(accounts, right));

        // 3. reversed 를 맨 끝에 붙이면 이름 순서까지 뒤집힌다.
        Comparator<Account> wrong = byBalance.thenComparing(Account::getOwner)
                .reversed();
        System.out.println("3. 끝에 reversed           " + sorted(accounts, wrong));

        // 4. null 이 섞인 값은 nullsFirst 나 nullsLast 로 감싸 정렬한다.
        List<String> names = Arrays.asList("lee", null, "kim");
        System.out.println("4. nullsLast               "
                + sorted(names,
                        Comparator.nullsLast(Comparator.<String>naturalOrder())));
    }
}
