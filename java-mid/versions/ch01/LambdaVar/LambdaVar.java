// 중급 1편: 람다식 매개변수의 var (Java 11, JEP 323)
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.function.BiFunction;

public class LambdaVar {
    @Target(ElementType.PARAMETER)
    @interface Trimmed {
    }

    public static void main(String[] args) {
        BiFunction<String, String, String> join = (@Trimmed var a, @Trimmed var b) -> a.strip() + "-" + b.strip();
        System.out.println(join.apply(" x ", " y "));
    }
}
