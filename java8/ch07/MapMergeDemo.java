import java.util.Map;
import java.util.TreeMap;

// 키가 있는지 검사한 뒤 더하는 코드를 merge 로 바꾸고, 단계마다 맵을 출력한다.
public class MapMergeDemo {
    public static void main(String[] args) {
        String[] accounts = {"110-001", "110-002", "110-001"};
        long[] amounts = {30_000L, 50_000L, 10_000L};

        // Java 7: containsKey 로 검사한 뒤 put
        Map<String, Long> byIf = new TreeMap<>();
        for (int i = 0; i < accounts.length; i++) {
            if (byIf.containsKey(accounts[i])) {
                byIf.put(accounts[i], byIf.get(accounts[i]) + amounts[i]);
            } else {
                byIf.put(accounts[i], amounts[i]);
            }
        }
        System.out.println("if/else          " + byIf);

        // Java 8: merge 한 줄. 키가 없으면 값을 넣고, 있으면 Long::sum 으로 더한다.
        Map<String, Long> sum = new TreeMap<>();
        for (int i = 0; i < accounts.length; i++) {
            sum.merge(accounts[i], amounts[i], Long::sum);
            System.out.println("merge " + accounts[i] + " " + amounts[i]
                    + "  " + sum);
        }

        // getOrDefault: 키가 없으면 기본값
        System.out.println("getOrDefault     " + sum.getOrDefault("110-009", 0L));

        // putIfAbsent: 키가 없을 때만 넣는다.
        sum.putIfAbsent("110-001", 0L);
        sum.putIfAbsent("110-003", 0L);
        System.out.println("putIfAbsent      " + sum);

        // merge 의 함수가 null 을 반환하면 그 키가 삭제된다.
        sum.merge("110-001", 0L, (a, b) -> null);
        System.out.println("merge(null 반환) " + sum);
    }
}
