import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Java 8 에서 Map, List, Collection 에 추가된 default 메서드
public class CollectionMethodDemo {
    public static void main(String[] args) {
        Map<String, Long> balance = new TreeMap<>();
        balance.put("110-001", 30_000L);

        // 1. getOrDefault: 키가 없으면 기본값
        System.out.println("getOrDefault     : " + balance.getOrDefault("110-009", 0L));

        // 2. putIfAbsent: 키가 없을 때만 넣는다.
        balance.putIfAbsent("110-001", 0L);
        balance.putIfAbsent("110-002", 0L);
        System.out.println("putIfAbsent      : " + balance);

        // 3. merge: 키가 없으면 값을 넣고, 있으면 함수로 합친다.
        balance.merge("110-001", 5_000L, Long::sum);
        balance.merge("110-003", 7_000L, Long::sum);
        System.out.println("merge            : " + balance);

        // 4. computeIfAbsent: 키가 없으면 값을 만들어 넣고 그 값을 반환한다.
        Map<String, List<Long>> history = new TreeMap<>();
        history.computeIfAbsent("110-001", k -> new ArrayList<>()).add(30_000L);
        history.computeIfAbsent("110-001", k -> new ArrayList<>()).add(5_000L);
        System.out.println("computeIfAbsent  : " + history);

        // 5. computeIfPresent, compute
        balance.computeIfPresent("110-002", (k, v) -> v + 100L);
        balance.compute("110-004", (k, v) -> v == null ? 1L : v + 1L);
        System.out.println("compute          : " + balance);

        // 6. forEach, replaceAll, entrySet().removeIf
        balance.replaceAll((k, v) -> v * 2);
        balance.entrySet().removeIf(e -> e.getValue() < 1_000L);
        StringBuilder sb = new StringBuilder();
        balance.forEach((k, v) -> sb.append(k).append('=').append(v).append(' '));
        System.out.println("forEach          : " + sb.toString().trim());

        // 7. List: removeIf, replaceAll, sort, forEach
        List<String> names = new ArrayList<>(Arrays.asList("lee", "kim", "", "park"));
        names.removeIf(String::isEmpty);
        names.replaceAll(String::toUpperCase);
        names.sort(Comparator.naturalOrder());
        System.out.println("List             : " + names);

        // 8. merge 의 함수가 null 을 반환하면 그 키가 삭제된다.
        balance.merge("110-001", 0L, (a, b) -> null);
        System.out.println("merge(null 반환) : " + balance.containsKey("110-001"));
    }
}
