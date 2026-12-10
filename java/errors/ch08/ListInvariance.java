// 8편 「배열과 제네릭의 차이」
// List<String> 은 List<Object> 의 하위 타입이 아니다.
import java.util.ArrayList;
import java.util.List;

public class ListInvariance {
    public static void main(String[] args) {
        List<String> strings = new ArrayList<>();
        List<Object> objects = strings;
    }
}
