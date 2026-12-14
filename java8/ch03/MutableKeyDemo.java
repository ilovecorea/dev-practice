import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// hashCode 에 쓰는 필드를 바꿀 수 있으면, Map 에 넣은 뒤 값을 바꿨을 때 그 키를 찾지 못한다.
public class MutableKeyDemo {

    static final class Customer {
        private String name;

        Customer(String name) {
            this.name = name;
        }

        void setName(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Customer && name.equals(((Customer) o).name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    public static void main(String[] args) {
        Customer key = new Customer("kim");
        Map<Customer, String> grades = new HashMap<>();
        grades.put(key, "GOLD");
        System.out.println("바꾸기 전 get(key)       : " + grades.get(key));

        key.setName("lee");
        System.out.println("바꾼 뒤 get(key)         : " + grades.get(key));
        System.out.println("바꾼 뒤 get(새 kim 객체) : " + grades.get(new Customer("kim")));
        System.out.println("size()                   : " + grades.size());
    }
}
