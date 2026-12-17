import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Java 8 에서 Map, List, Collection 에 추가된 default 메서드:
// 키별 목록과 값 일괄 변경
public class CollectionMethodDemo {
    public static void main(String[] args) {
        // 1. computeIfAbsent: 키가 없으면 값을 만들어 넣고 그 값을 반환한다.
        Map<String, List<Long>> history = new TreeMap<>();
        history.computeIfAbsent("110-001", k -> new ArrayList<>()).add(30_000L);
        history.computeIfAbsent("110-001", k -> new ArrayList<>()).add(5_000L);
        history.computeIfAbsent("110-002", k -> new ArrayList<>()).add(7_000L);
        System.out.println("computeIfAbsent    " + history);

        // 2. computeIfPresent, compute
        Map<String, Long> balance = new TreeMap<>();
        balance.put("110-001", 35_000L);
        balance.put("110-002", 0L);
        balance.computeIfPresent("110-002", (k, v) -> v + 100L);
        balance.compute("110-003", (k, v) -> v == null ? 1L : v + 1L);
        System.out.println("compute            " + balance);

        // 3. replaceAll, entrySet().removeIf, forEach
        balance.replaceAll((k, v) -> v * 2);
        System.out.println("replaceAll         " + balance);
        balance.entrySet().removeIf(e -> e.getValue() < 1_000L);
        System.out.println("removeIf           " + balance);
        StringBuilder sb = new StringBuilder();
        balance.forEach((k, v) -> sb.append(k).append('=').append(v).append(' '));
        System.out.println("forEach            " + sb.toString().trim());

        // 4. List: removeIf, replaceAll, sort
        List<String> names =
                new ArrayList<>(Arrays.asList("lee", "kim", "", "park"));
        names.removeIf(String::isEmpty);
        System.out.println("List.removeIf      " + names);
        names.replaceAll(String::toUpperCase);
        System.out.println("List.replaceAll    " + names);
        names.sort(Comparator.naturalOrder());
        System.out.println("List.sort          " + names);
    }
}
