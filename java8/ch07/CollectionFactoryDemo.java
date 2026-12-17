import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// List.of, Set.of, Map.of (Java 9), List.copyOf (Java 10) 를
// Java 8 코드로 대체한다.
public class CollectionFactoryDemo {

    // Map.of 대신: static 블록에서 채운 뒤 수정할 수 없는 맵으로 감싼다.
    static final Map<String, String> TYPE_NAMES;
    static {
        Map<String, String> m = new HashMap<>();
        m.put("D", "입금");
        m.put("W", "출금");
        TYPE_NAMES = Collections.unmodifiableMap(m);
    }

    static String tryAdd(List<String> list) {
        try {
            list.add("X");
            return "add 성공";
        } catch (UnsupportedOperationException e) {
            return "add 는 UnsupportedOperationException";
        }
    }

    public static void main(String[] args) {
        // 1. Arrays.asList: 크기는 못 바꾸지만 set 으로 원소를 바꿀 수 있다.
        List<String> asList = Arrays.asList("D", "W", "T");
        System.out.println("Arrays.asList: " + tryAdd(asList));
        asList.set(0, "Z");
        System.out.println("Arrays.asList.set: " + asList);

        // 2. List.of 와 같은 결과: 수정할 수 없는 리스트
        List<String> fixed =
                Collections.unmodifiableList(Arrays.asList("D", "W", "T"));
        System.out.println("unmodifiableList: " + tryAdd(fixed));
        try {
            fixed.set(0, "Z");
        } catch (UnsupportedOperationException e) {
            System.out.println("unmodifiableList.set: "
                    + "UnsupportedOperationException");
        }

        // 3. 원소가 없거나 하나일 때
        System.out.println("emptyList: " + Collections.emptyList() + " "
                + tryAdd(Collections.<String>emptyList()));
        System.out.println("singletonList: " + Collections.singletonList("D"));

        // 4. Set.of 대신
        Set<String> types =
                Collections.unmodifiableSet(new HashSet<>(Arrays.asList("D", "W")));
        System.out.println("unmodifiableSet: " + types.contains("D") + " "
                + types.size());

        // 5. Map.of 대신
        System.out.println("unmodifiableMap: " + TYPE_NAMES.get("D"));
        try {
            TYPE_NAMES.put("T", "이체");
        } catch (UnsupportedOperationException e) {
            System.out.println("unmodifiableMap.put: "
                    + "UnsupportedOperationException");
        }
    }
}
