// 8편 「instanceof의 타입 인수」
// Object 타입 변수는 실행 중에 타입 인수를 확인할 수 없으므로 Java 25에서도 오류다.
import java.util.List;

public class InstanceofUnsafe {
    static boolean check(Object o) {
        return o instanceof List<String>;
    }
}
