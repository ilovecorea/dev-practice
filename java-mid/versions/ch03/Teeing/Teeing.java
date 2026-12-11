// 중급 3편: Collectors.teeing (Java 12 추가, LTS 기준 Java 17)
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Teeing {
    public static void main(String[] args) {
        List<Integer> scores = Arrays.asList(70, 85, 90, 65);
        String summary = scores.stream().collect(Collectors.teeing(
            Collectors.counting(),
            Collectors.summingInt(s -> s),
            (count, sum) -> count + "명, 평균 " + (sum / count)));
        System.out.println(summary);
    }
}
