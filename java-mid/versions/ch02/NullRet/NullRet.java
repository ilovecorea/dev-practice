// 중급 2편 "null 반환과 Optional" 절. 글에 실린 코드 그대로다.
// Java 17 이상은 무엇이 null 이었는지 메시지로 알려 주고, Java 8과 11은 예외 이름만 출력한다.
import java.util.HashMap;
import java.util.Map;

public class NullRet {
    static Map<String, String> nicknames = new HashMap<>();
    static String findNickname(String id) {
        return nicknames.get(id);
    }

    public static void main(String[] args) {
        nicknames.put("kim", "kimchi");
        System.out.println(findNickname("kim").toUpperCase());
        System.out.println(findNickname("lee").toUpperCase());
    }
}
