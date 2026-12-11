// 중급 1편 "람다식과 검사 예외" 절.
// Function 의 apply 에는 throws 선언이 없으므로, 람다식 본문에서 IOException 을 그대로 던질 수 없다.
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;

public class CheckedInLambda {
    Function<Path, String> read = p -> new String(Files.readAllBytes(p));
}
