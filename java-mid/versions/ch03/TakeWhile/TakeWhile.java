// 중급 3편: takeWhile, dropWhile, 조건을 받는 iterate (Java 9 추가, LTS 기준 Java 11)
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TakeWhile {
    public static void main(String[] args) {
        List<Integer> temps = Arrays.asList(18, 21, 25, 31, 24, 33);
        System.out.println(temps.stream().takeWhile(t -> t < 30).collect(Collectors.toList()));
        System.out.println(temps.stream().dropWhile(t -> t < 30).collect(Collectors.toList()));
        System.out.println(Stream.iterate(1, n -> n <= 100, n -> n * 2).collect(Collectors.toList()));
    }
}
