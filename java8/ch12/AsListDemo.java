import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// Arrays.asList 와 Collections.unmodifiableList 는 원본을 감싼 목록이다.
public class AsListDemo {

    public static void main(String[] args) {
        String[] codes = {"01", "02", "03"};
        List<String> view = Arrays.asList(codes);
        view.set(0, "99");
        System.out.println("배열도 바뀐다: " + codes[0]);
        try {
            view.add("04");
        } catch (UnsupportedOperationException e) {
            System.out.println("add: UnsupportedOperationException");
        }
        List<String> copy = new ArrayList<>(Arrays.asList(codes));
        copy.add("04");
        System.out.println("복사한 목록: " + copy);

        List<String> source = new ArrayList<>(Arrays.asList("01", "02"));
        List<String> readOnly = Collections.unmodifiableList(source);
        source.add("03");
        System.out.println("읽기 전용 목록도 바뀐다: " + readOnly);
        List<String> snapshot = Collections.unmodifiableList(
                new ArrayList<>(source));
        source.add("04");
        System.out.println("복사한 뒤 감싼 목록: " + snapshot);
    }
}
