import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// unmodifiableList 는 원본을 감싼 뷰이고,
// 복사한 뒤 감싸면 원본과 끊어진다(List.copyOf 대신).
public class ViewCopyDemo {
    public static void main(String[] args) {
        List<String> source = new ArrayList<>(Arrays.asList("D", "W"));
        List<String> view = Collections.unmodifiableList(source);
        List<String> copy = Collections.unmodifiableList(new ArrayList<>(source));
        System.out.println("변경 전  원본 " + source + "  뷰 " + view
                + "  복사본 " + copy);

        source.add("T");
        System.out.println("변경 뒤  원본 " + source + "  뷰 " + view
                + "  복사본 " + copy);

        // Arrays.asList 는 null 을 담을 수 있다.
        // List.of(null) 은 NullPointerException 이다.
        System.out.println("asList(null 포함): " + Arrays.asList("D", null));
    }
}
