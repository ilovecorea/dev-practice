// 중급 3편: Stream.toList() (Java 16 추가, LTS 기준 Java 17)
import java.util.List;
import java.util.stream.Stream;

public class ToList {
    public static void main(String[] args) {
        List<String> b = Stream.of("x", "y").toList();
        System.out.println(b);
    }
}
