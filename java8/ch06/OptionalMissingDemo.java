import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

// Java 9 이후에 추가된 Optional 메서드를 Java 8 코드로 대체한다.
public class OptionalMissingDemo {
    public static void main(String[] args) {
        Optional<String> found = Optional.of("kim");
        Optional<String> missing = Optional.empty();

        // 1. isEmpty() (Java 11) → !isPresent()
        System.out.println("isEmpty: " + !missing.isPresent());

        // 2. 인자 없는 orElseThrow() (Java 10)
        //    → 같은 예외를 만드는 공급자를 orElseThrow 에 넘긴다.
        System.out.println("orElseThrow: "
                + found.orElseThrow(NoSuchElementException::new));

        // 3. ifPresentOrElse(동작, 없을 때 동작) (Java 9) → if 와 else
        if (missing.isPresent()) {
            System.out.println("ifPresentOrElse: " + missing.get());
        } else {
            System.out.println("ifPresentOrElse: 값 없음");
        }

        // 4. or(다른 Optional 공급자) (Java 9) → isPresent 로 나눈다.
        Optional<String> result = missing.isPresent()
                ? missing : Optional.of("기본 예금주");
        System.out.println("or: " + result.get());

        // 5. stream() (Java 9) → filter 와 map
        List<Optional<String>> owners =
                Arrays.asList(found, missing, Optional.of("lee"));
        List<String> present = owners.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        System.out.println("stream: " + present);

        // Optional 은 Serializable 이 아니다.
        Object o = found;
        System.out.println("Serializable: " + (o instanceof Serializable));
    }
}
