import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// equals 만 작성하고 hashCode 를 빠뜨리면, 해시를 쓰는 컬렉션에서만 객체를 찾지 못한다.
public class HashCodeMissingDemo {

    static final class Account {
        private final String no;

        Account(String no) {
            this.no = no;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Account && no.equals(((Account) o).no);
        }
        // hashCode 가 없다.
    }

    public static void main(String[] args) {
        Account a = new Account("110-001");
        Account b = new Account("110-001");

        System.out.println("a.equals(b)     : " + a.equals(b));
        System.out.println("해시 코드 같음  : " + (a.hashCode() == b.hashCode()));

        List<Account> list = new ArrayList<>();
        list.add(a);
        System.out.println("list.contains(b): " + list.contains(b));

        Set<Account> set = new HashSet<>();
        set.add(a);
        System.out.println("set.contains(b) : " + set.contains(b));
        set.add(b);
        System.out.println("set.size()      : " + set.size());
    }
}
