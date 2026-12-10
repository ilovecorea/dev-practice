// 8편 「raw 타입의 형 변환 예외」
// List<String> 으로 선언하면 정수를 넣는 줄에서 컴파일 오류가 난다.
import java.util.ArrayList;
import java.util.List;

public class TypedList {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>();
        names.add("Kim");
        names.add(42);
    }
}
