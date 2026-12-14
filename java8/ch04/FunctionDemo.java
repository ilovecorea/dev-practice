import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;
import java.util.function.UnaryOperator;

// java.util.function 의 인터페이스를 하나씩 호출한다.
public class FunctionDemo {
    public static void main(String[] args) {
        Function<String, Integer> length = s -> s.length();
        System.out.println("Function       : " + length.apply("110-001"));

        BiFunction<Long, Long, Long> add = (a, b) -> a + b;
        System.out.println("BiFunction     : " + add.apply(30_000L, 20_000L));

        UnaryOperator<String> trim = s -> s.trim();
        System.out.println("UnaryOperator  : [" + trim.apply("  kim  ") + "]");

        BinaryOperator<Long> max = (a, b) -> a >= b ? a : b;
        System.out.println("BinaryOperator : " + max.apply(30_000L, 20_000L));

        Predicate<String> isEmpty = s -> s.isEmpty();
        System.out.println("Predicate      : " + isEmpty.test(""));

        Supplier<List<String>> newList = () -> new ArrayList<>();
        System.out.println("Supplier       : " + newList.get());

        Consumer<String> print = s -> System.out.println("Consumer       : " + s);
        print.accept("kim");

        Runnable task = () -> System.out.println("Runnable       : 실행");
        task.run();

        // 기본 타입 전용 인터페이스는 long 을 Long 으로 바꾸지 않는다.
        ToLongFunction<String> parse = s -> Long.parseLong(s);
        LongUnaryOperator withFee = amount -> amount + 500L;
        System.out.println("ToLongFunction : " + withFee.applyAsLong(parse.applyAsLong("10000")));
    }
}
