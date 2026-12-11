// 중급 3편: mapMulti (Java 16 추가, LTS 기준 Java 17)
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MapMulti {
    public static void main(String[] args) {
        List<String> lines = Arrays.asList("pen:2", "book:0", "cup:3");
        List<String> units = lines.stream()
            .<String>mapMulti((line, sink) -> {
                String[] p = line.split(":");
                for (int i = 0; i < Integer.parseInt(p[1]); i++) {
                    sink.accept(p[0]);
                }
            })
            .collect(Collectors.toList());
        System.out.println(units);
    }
}
