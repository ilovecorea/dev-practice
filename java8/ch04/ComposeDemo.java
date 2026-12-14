import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

// Comparator, Predicate, Function 의 default 메서드와 static 메서드로 함수를 조합한다.
public class ComposeDemo {

    static final class Account {
        private final String no;
        private final String owner;
        private final long balance;

        Account(String no, String owner, long balance) {
            this.no = no;
            this.owner = owner;
            this.balance = balance;
        }

        String getNo() { return no; }
        String getOwner() { return owner; }
        long getBalance() { return balance; }

        @Override
        public String toString() { return owner + "(" + balance + ")"; }
    }

    public static void main(String[] args) {
        List<Account> accounts = new ArrayList<>();
        accounts.add(new Account("110-003", "park", 30_000L));
        accounts.add(new Account("110-001", "kim", 50_000L));
        accounts.add(new Account("110-002", "lee", 50_000L));
        accounts.add(new Account("110-004", "choi", 0L));

        // Comparator: 잔액이 큰 순서, 잔액이 같으면 예금주 이름순
        Comparator<Account> byBalanceDesc = Comparator.comparingLong(Account::getBalance).reversed();
        accounts.sort(byBalanceDesc.thenComparing(Account::getOwner));
        System.out.println("정렬          : " + accounts);

        // Predicate: and, or, negate
        Predicate<Account> hasBalance = a -> a.getBalance() > 0;
        Predicate<Account> isKim = a -> a.getOwner().equals("kim");
        System.out.println("and           : " + filter(accounts, hasBalance.and(isKim)));
        System.out.println("or            : " + filter(accounts, isKim.or(hasBalance.negate())));
        System.out.println("negate        : " + filter(accounts, hasBalance.negate()));

        // Function: andThen 은 앞의 함수부터, compose 는 뒤의 함수부터 실행한다.
        Function<String, String> trim = String::trim;
        Function<String, String> upper = String::toUpperCase;
        Function<String, Integer> length = String::length;
        System.out.println("andThen       : " + trim.andThen(upper).andThen(length).apply("  kim  "));
        System.out.println("compose       : " + length.compose(trim).apply("  kim  "));

        // null 이 섞인 값을 정렬할 때는 nullsFirst 나 nullsLast 로 감싼다.
        List<String> names = new ArrayList<>();
        names.add("lee");
        names.add(null);
        names.add("kim");
        names.sort(Comparator.nullsLast(Comparator.naturalOrder()));
        System.out.println("nullsLast     : " + names);
    }

    static List<Account> filter(List<Account> accounts, Predicate<Account> condition) {
        List<Account> result = new ArrayList<>();
        for (Account a : accounts) {
            if (condition.test(a)) {
                result.add(a);
            }
        }
        return result;
    }
}
