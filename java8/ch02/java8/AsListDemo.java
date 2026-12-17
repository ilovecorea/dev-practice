import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// Arrays.asList 의 리스트는 원소를 바꿀 수 있다.
// unmodifiableList 로 감싸면 바꿀 수 없다.
public class AsListDemo {
    public static void main(String[] args) {
        List<String> codes = Arrays.asList("D", "W");
        codes.set(0, "X");
        System.out.println("asList, set 뒤 = " + codes);
        try {
            codes.add("T");
        } catch (UnsupportedOperationException e) {
            System.out.println("asList, add = " + e.getClass().getSimpleName());
        }

        List<String> fixed = Collections.unmodifiableList(Arrays.asList("D", "W"));
        try {
            fixed.set(0, "X");
        } catch (UnsupportedOperationException e) {
            System.out.println("감싼 리스트, set = "
                    + e.getClass().getSimpleName());
        }
        System.out.println("감싼 리스트 = " + fixed);
    }
}
