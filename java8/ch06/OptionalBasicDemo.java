import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// Optional 을 만들고, 값을 꺼내고, 값이 있을 때만 바꾼다.
public class OptionalBasicDemo {

    static final Map<String, String> OWNERS = new HashMap<>();
    static {
        OWNERS.put("110-001", "kim");
        OWNERS.put("110-002", "  ");
    }

    // 값이 없을 수 있는 조회는 null 대신 Optional 을 반환한다.
    static Optional<String> findOwner(String accountNo) {
        return Optional.ofNullable(OWNERS.get(accountNo));
    }

    public static void main(String[] args) {
        Optional<String> found = findOwner("110-001");
        Optional<String> missing = findOwner("999-999");

        System.out.println("found: " + found);
        System.out.println("missing: " + missing);
        System.out.println("isPresent: " + found.isPresent() + " "
                + missing.isPresent());
        System.out.println("orElse: " + found.orElse("미등록") + " "
                + missing.orElse("미등록"));

        // map 과 filter 는 값이 있을 때만 실행된다.
        System.out.println("map: "
                + found.map(String::toUpperCase).orElse("미등록"));
        System.out.println("map(없음): "
                + missing.map(String::toUpperCase).orElse("미등록"));
        System.out.println("filter: " + findOwner("110-002")
                .filter(s -> !s.trim().isEmpty())
                .orElse("미등록"));

        found.ifPresent(owner -> System.out.println("ifPresent: " + owner));
        missing.ifPresent(owner -> System.out.println("ifPresent(없음): " + owner));
    }
}
