// 중급 2편 "Java 11의 Optional 메서드" 절.
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class Optional11 {
    static Optional<String> fromCache(String id) { return Optional.empty(); }
    static Optional<String> fromDb(String id) {
        System.out.println("  fromDb 호출");
        return Optional.of("db-" + id);
    }

    public static void main(String[] args) {
        Optional<String> none = Optional.empty();
        System.out.println(none.isEmpty());
        none.ifPresentOrElse(v -> System.out.println("값: " + v), () -> System.out.println("값 없음"));
        System.out.println(fromCache("kim").or(() -> fromDb("kim")).get());
        System.out.println(Optional.of("Kim").orElseThrow());
        List<Optional<String>> list = Arrays.asList(Optional.of("a"), Optional.empty(), Optional.of("b"));
        list.stream().flatMap(Optional::stream).forEach(System.out::println);
    }
}
