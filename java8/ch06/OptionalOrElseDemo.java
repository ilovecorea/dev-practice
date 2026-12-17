import java.util.Optional;

// orElse 와 orElseGet 이 기본값을 계산하는 시점을 비교한다.
public class OptionalOrElseDemo {

    static String defaultOwner() {
        System.out.println("  (defaultOwner 호출됨)");
        return "미등록";
    }

    public static void main(String[] args) {
        Optional<String> found = Optional.of("kim");
        Optional<String> missing = Optional.empty();

        // orElse 의 인자는 값이 있어도 계산된다.
        System.out.println("값 있음, orElse");
        found.orElse(defaultOwner());
        // orElseGet 은 값이 없을 때만 함수를 실행한다.
        System.out.println("값 있음, orElseGet");
        found.orElseGet(OptionalOrElseDemo::defaultOwner);
        System.out.println("값 없음, orElseGet");
        System.out.println("결과: "
                + missing.orElseGet(OptionalOrElseDemo::defaultOwner));
    }
}
