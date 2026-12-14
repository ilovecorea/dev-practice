import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// 세 메서드를 작성한 Account 로 MissingDemo 와 같은 확인을 한다.
public class AccountDemo {
    public static void main(String[] args) {
        Account a = new Account("110-001", "kim", 50_000L);
        Account b = new Account("110-001", "kim", 50_000L);

        System.out.println("a == b          : " + (a == b));
        System.out.println("a.equals(b)     : " + a.equals(b));

        List<Account> list = new ArrayList<>();
        list.add(a);
        System.out.println("list.contains(b): " + list.contains(b));

        Set<Account> set = new HashSet<>();
        set.add(a);
        set.add(b);
        System.out.println("set.size()      : " + set.size());

        Map<Account, String> grades = new HashMap<>();
        grades.put(a, "일반");
        System.out.println("grades.get(b)   : " + grades.get(b));

        System.out.println("toString        : " + a);

        Account c = a.deposit(10_000L);
        System.out.println("입금 뒤 a       : " + a);
        System.out.println("입금 뒤 c       : " + c);

        try {
            new Account("110-002", "lee", -1L);
        } catch (IllegalArgumentException e) {
            System.out.println("예외            : " + e.getMessage());
        }
        try {
            new Account(null, "lee", 0L);
        } catch (NullPointerException e) {
            System.out.println("예외            : NullPointerException: " + e.getMessage());
        }
    }
}
