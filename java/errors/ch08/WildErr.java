// 8편 「와일드카드의 제약」
// ? extends 리스트에는 값을 넣을 수 없고, ? super 리스트에서 꺼낸 값은 Object 로만 받을 수 있다.
import java.util.List;

public class WildErr {
    static void add(List<? extends Number> numbers) {
        numbers.add(1);
    }

    static void read(List<? super Integer> target) {
        Integer i = target.get(0);
    }
}
