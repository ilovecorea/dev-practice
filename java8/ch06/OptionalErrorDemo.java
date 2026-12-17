import java.util.NoSuchElementException;
import java.util.Optional;

// 값이 없을 때 예외가 발생하는 세 가지 경우
public class OptionalErrorDemo {
    public static void main(String[] args) {
        Optional<String> missing = Optional.empty();

        // 값이 없으면 지정한 예외를 던진다.
        try {
            missing.orElseThrow(
                    () -> new IllegalArgumentException("없는 계좌: 999-999"));
        } catch (IllegalArgumentException e) {
            System.out.println("orElseThrow: " + e.getMessage());
        }
        // isPresent 로 확인하지 않고 get 을 호출한다.
        try {
            missing.get();
        } catch (NoSuchElementException e) {
            System.out.println("get: NoSuchElementException: " + e.getMessage());
        }
        // of 에 null 을 넘긴다. null 일 수 있으면 ofNullable 을 쓴다.
        String owner = null;
        try {
            Optional.of(owner);
        } catch (NullPointerException e) {
            System.out.println("Optional.of(null): NullPointerException");
        }
        System.out.println("Optional.ofNullable(null): "
                + Optional.ofNullable(owner));
    }
}
