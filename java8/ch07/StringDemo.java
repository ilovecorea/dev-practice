import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;

// isBlank, strip, repeat, lines (Java 11) 를 Java 8 코드로 대체하고, Java 8 에 추가된 String.join 을 쓴다.
public class StringDemo {

    // isBlank 대신. trim 은 코드값이 U+0020 이하인 문자만 지운다.
    static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    // 유니코드 공백까지 검사하는 isBlank
    static boolean isBlankUnicode(String s) {
        if (s == null) {
            return true;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // repeat 대신
    static String repeat(String s, int count) {
        StringBuilder sb = new StringBuilder(s.length() * count);
        for (int i = 0; i < count; i++) {
            sb.append(s);
        }
        return sb.toString();
    }

    // 왼쪽을 채워 길이를 맞춘다.
    static String leftPad(String s, int length, char pad) {
        StringBuilder sb = new StringBuilder();
        for (int i = s.length(); i < length; i++) {
            sb.append(pad);
        }
        return sb.append(s).toString();
    }

    public static void main(String[] args) {
        String ideographic = "　";   // 전각 공백(U+3000)

        System.out.println("isBlank(\"  \")        : " + isBlank("  "));
        System.out.println("isBlank(전각 공백)   : " + isBlank(ideographic) + ", 유니코드 검사 " + isBlankUnicode(ideographic));
        System.out.println("trim(전각 공백 포함) : [" + (ideographic + "kim" + ideographic).trim() + "]");

        System.out.println("repeat               : " + repeat("-", 10));
        System.out.println("leftPad              : " + leftPad("1234", 10, '0'));
        System.out.println("String.format        : " + String.format("%010d", 1234));

        // lines 대신 split. 끝의 빈 문자열은 버려진다.
        String text = "첫째 줄\n둘째 줄\r\n셋째 줄\n";
        System.out.println("split 줄 나누기      : " + Arrays.asList(text.split("\\r?\\n")));

        // Java 8 에 추가된 String.join 과 StringJoiner
        List<String> accounts = Arrays.asList("110-001", "110-002", "110-003");
        System.out.println("String.join          : " + String.join(", ", accounts));
        StringJoiner joiner = new StringJoiner(", ", "[", "]");
        joiner.setEmptyValue("없음");
        System.out.println("StringJoiner(빈 값)  : " + joiner);
        joiner.add("D").add("W");
        System.out.println("StringJoiner         : " + joiner);

        // split 의 함정: 구분자는 정규식이고, 끝의 빈 칸은 버려진다.
        System.out.println("split(\"|\")           : " + Arrays.asList("a|b".split("|")));
        System.out.println("split(\"\\\\|\")         : " + Arrays.asList("a|b".split("\\|")));
        System.out.println("split(\",\")           : " + Arrays.asList("a,b,,".split(",")).size() + "칸");
        System.out.println("split(\",\", -1)       : " + Arrays.asList("a,b,,".split(",", -1)).size() + "칸");

        // chars 는 IntStream 을 반환한다.
        List<Character> digits = new ArrayList<>();
        "110-001".chars().filter(Character::isDigit).forEach(c -> digits.add((char) c));
        System.out.println("chars                : " + digits);
    }
}
