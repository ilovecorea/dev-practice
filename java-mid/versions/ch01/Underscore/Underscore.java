// 중급 1편: 람다식에서 쓰지 않는 매개변수 _ (Java 22 정식, JEP 456)
import java.util.Map;
import java.util.TreeMap;

public class Underscore {
    public static void main(String[] args) {
        Map<String, Integer> stock = new TreeMap<>(Map.of("apple", 3, "pear", 0, "fig", 5));
        int[] total = { 0 };
        stock.forEach((_, qty) -> total[0] += qty);
        System.out.println(total[0]);
    }
}
