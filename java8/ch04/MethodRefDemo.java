import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

// 메서드 참조의 네 가지 꼴과, 같은 뜻의 람다
public class MethodRefDemo {

    static final class Account {
        private final String no;

        Account(String no) {
            this.no = no;
        }

        String getNo() { return no; }

        boolean sameNo(String other) { return no.equals(other); }
    }

    public static void main(String[] args) {
        // 1. 정적 메서드: 클래스::정적메서드
        Function<String, Long> parse1 = s -> Long.parseLong(s);
        Function<String, Long> parse2 = Long::parseLong;
        System.out.println("정적 메서드: " + parse1.apply("100")
                + " " + parse2.apply("100"));

        // 2. 특정 객체의 인스턴스 메서드: 객체::메서드
        Account account = new Account("110-001");
        Function<String, Boolean> same1 = s -> account.sameNo(s);
        Function<String, Boolean> same2 = account::sameNo;
        System.out.println("특정 객체의 메서드: " + same1.apply("110-001")
                + " " + same2.apply("110-002"));

        // 3. 첫 번째 인자의 인스턴스 메서드: 클래스::메서드
        Function<Account, String> no1 = a -> a.getNo();
        Function<Account, String> no2 = Account::getNo;
        BiFunction<String, String, Boolean> eq = String::equalsIgnoreCase;
        System.out.println("첫 인자의 메서드: " + no1.apply(account)
                + " " + no2.apply(account) + " " + eq.apply("KIM", "kim"));

        // 4. 생성자: 클래스::new
        Function<String, Account> create1 = s -> new Account(s);
        Function<String, Account> create2 = Account::new;
        Supplier<List<String>> list = ArrayList::new;
        System.out.println("생성자: " + create1.apply("110-002").getNo()
                + " " + create2.apply("110-003").getNo() + " " + list.get());
    }
}
