import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

// 지역 변수를 바꾸지 않고 합계를 구하는 방법과, 체크 예외를 다루는 방법
public class CaptureDemo {

    // 체크 예외를 던질 수 있는 함수형 인터페이스를 직접 정의한다.
    @FunctionalInterface
    interface IoFunction<T, R> {
        R apply(T t) throws IOException;
    }

    // 체크 예외를 UncheckedIOException 으로 감싸 Function 으로 바꾼다.
    static <T, R> Function<T, R> unchecked(IoFunction<T, R> f) {
        return t -> {
            try {
                return f.apply(t);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };
    }

    public static void main(String[] args) {
        List<Long> amounts = Arrays.asList(30_000L, 20_000L);

        // 1. 합계는 반복문으로 구한다.
        long total = 0L;
        for (long amount : amounts) {
            total += amount;
        }
        System.out.println("반복문 합계: " + total);

        // 2. 스트림의 sum 을 쓴다(5편).
        System.out.println("스트림 합계: " + amounts.stream()
                .mapToLong(Long::longValue)
                .sum());

        // 3. 람다는 변수의 값을 만들 때의 값으로 기억한다.
        List<Supplier<String>> suppliers = new ArrayList<>();
        for (String code : Arrays.asList("D", "W")) {
            suppliers.add(() -> "코드 " + code);
        }
        for (Supplier<String> s : suppliers) {
            System.out.println("기억한 값: " + s.get());
        }

        // 4. 체크 예외는 감싸서 던진다.
        Function<String, Long> size =
                unchecked(path -> Files.size(Paths.get(path)));
        try {
            size.apply("/없는/파일");
        } catch (UncheckedIOException e) {
            System.out.println("감싼 예외: "
                    + e.getCause().getClass().getSimpleName());
        }
    }
}
