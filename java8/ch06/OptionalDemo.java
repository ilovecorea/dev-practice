import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

// Optional 을 만들고 값을 꺼내는 방법
public class OptionalDemo {

    static final Map<String, String> OWNERS = new HashMap<>();
    static {
        OWNERS.put("110-001", "kim");
        OWNERS.put("110-002", "  ");
    }

    // 값이 없을 수 있는 조회는 null 대신 Optional 을 반환한다.
    static Optional<String> findOwner(String accountNo) {
        return Optional.ofNullable(OWNERS.get(accountNo));
    }

    static String defaultOwner() {
        System.out.println("  (defaultOwner 호출됨)");
        return "미등록";
    }

    public static void main(String[] args) {
        Optional<String> found = findOwner("110-001");
        Optional<String> missing = findOwner("999-999");

        System.out.println("isPresent        : " + found.isPresent() + " " + missing.isPresent());
        System.out.println("orElse           : " + found.orElse("미등록") + " " + missing.orElse("미등록"));

        // map 과 filter 는 값이 있을 때만 실행된다.
        System.out.println("map              : " + found.map(String::toUpperCase).orElse("미등록"));
        System.out.println("map(없음)        : " + missing.map(String::toUpperCase).orElse("미등록"));
        System.out.println("filter           : " + findOwner("110-002").filter(s -> !s.trim().isEmpty()).orElse("미등록"));

        // orElse 의 인자는 값이 있어도 계산된다. orElseGet 은 값이 없을 때만 계산한다.
        System.out.println("orElse(메서드)");
        found.orElse(defaultOwner());
        System.out.println("orElseGet(메서드)");
        found.orElseGet(OptionalDemo::defaultOwner);

        // 값이 없으면 예외를 던진다.
        try {
            missing.orElseThrow(() -> new IllegalArgumentException("없는 계좌: 999-999"));
        } catch (IllegalArgumentException e) {
            System.out.println("orElseThrow      : " + e.getMessage());
        }
        try {
            missing.get();
        } catch (NoSuchElementException e) {
            System.out.println("get              : NoSuchElementException: " + e.getMessage());
        }
        try {
            Optional.of(OWNERS.get("999-999"));
        } catch (NullPointerException e) {
            System.out.println("Optional.of(null): NullPointerException");
        }

        found.ifPresent(owner -> System.out.println("ifPresent        : " + owner));
    }
}
