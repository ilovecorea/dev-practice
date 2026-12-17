import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;

// lines (Java 11) 를 split 으로 대체하고,
// split 의 함정과 Java 8 에 추가된 String.join 을 확인한다.
public class SplitJoinDemo {
    public static void main(String[] args) {
        // 1. lines 대신 split. 끝의 빈 칸은 버려진다.
        String text = "첫째 줄\n둘째 줄\r\n셋째 줄\n";
        System.out.println("split 줄 나누기     "
                + Arrays.asList(text.split("\\r?\\n")));

        // 2. split 의 인자는 정규식이다.
        System.out.println("split(\"|\")          "
                + Arrays.asList("a|b".split("|")));
        System.out.println("split(\"\\\\|\")        "
                + Arrays.asList("a|b".split("\\|")));

        // 3. 끝의 빈 칸은 버려진다. 둘째 인자에 -1 을 넘기면 남는다.
        System.out.println("split(\",\")          "
                + Arrays.asList("a,b,,".split(",")).size() + "칸");
        System.out.println("split(\",\", -1)      "
                + Arrays.asList("a,b,,".split(",", -1)).size() + "칸");

        // 4. Java 8 에 추가된 String.join 과 StringJoiner
        List<String> accounts = Arrays.asList("110-001", "110-002", "110-003");
        System.out.println("String.join         " + String.join(", ", accounts));
        StringJoiner joiner = new StringJoiner(", ", "[", "]");
        joiner.setEmptyValue("없음");
        System.out.println("StringJoiner(빈 값) " + joiner);
        joiner.add("D").add("W");
        System.out.println("StringJoiner        " + joiner);

        // 5. chars 는 IntStream 을 반환한다.
        List<Character> digits = new ArrayList<>();
        "110-001".chars()
                .filter(Character::isDigit)
                .forEach(c -> digits.add((char) c));
        System.out.println("chars               " + digits);
    }
}
