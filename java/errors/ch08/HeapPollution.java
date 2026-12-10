// 8편 「가변 인수와 @SafeVarargs」
// @SafeVarargs 가 없으면 -Xlint:unchecked 에서 힙 오염 경고가 나온다.
import java.util.ArrayList;
import java.util.List;

public class HeapPollution {
    private <T> List<T> listOf(T... items) {
        List<T> list = new ArrayList<>();
        for (T item : items) {
            list.add(item);
        }
        return list;
    }
}
