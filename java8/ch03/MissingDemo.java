import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// equals, hashCode, toString 을 작성하지 않은 클래스는 Object 의 메서드를 그대로 쓴다.
public class MissingDemo {

    static final class Account {
        private final String no;
        private final String owner;

        Account(String no, String owner) {
            this.no = no;
            this.owner = owner;
        }
    }

    public static void main(String[] args) {
        Account a = new Account("110-001", "kim");
        Account b = new Account("110-001", "kim");

        System.out.println("a == b          : " + (a == b));
        System.out.println("a.equals(b)     : " + a.equals(b));

        List<Account> list = new ArrayList<>();
        list.add(a);
        System.out.println("list.contains(b): " + list.contains(b));

        Set<Account> set = new HashSet<>();
        set.add(a);
        set.add(b);
        System.out.println("set.size()      : " + set.size());

        Map<Account, Long> balances = new HashMap<>();
        balances.put(a, 50_000L);
        System.out.println("balances.get(b) : " + balances.get(b));

        String text = a.toString();
        System.out.println("toString 형식   : " + text.replaceAll("@[0-9a-f]+$", "@<해시 코드 16진수>"));
    }
}
