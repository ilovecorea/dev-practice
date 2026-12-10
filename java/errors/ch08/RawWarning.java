// 8편 「raw 타입의 형 변환 예외」
// raw 타입을 쓴 코드는 컴파일은 되지만, -Xlint:unchecked 를 붙이면 경고 내용을 볼 수 있다.
import java.util.ArrayList;
import java.util.List;

public class RawWarning {
    public static void main(String[] args) {
        List names = new ArrayList();
        names.add("Kim");
        names.add(42);
    }
}
