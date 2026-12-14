import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.function.Function;

// Function.apply 에는 throws 가 없어서, 람다 안에서 체크 예외를 던질 수 없다.
public class CheckedError {
    public static void main(String[] args) {
        Function<String, Long> size = path -> Files.size(Paths.get(path));
        System.out.println(size.apply("/etc/hosts"));
    }
}
