import java.util.List;

// 타입 소거: 실행 때 List<String> 과 List<Integer> 는 같은 List 라 구분할 수 없다.
public class ErasureError {

    static void print(List<String> names) {}

    static void print(List<Integer> numbers) {}

    static boolean isNames(Object o) {
        return o instanceof List<String>;
    }
}
