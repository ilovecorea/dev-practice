import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// 같은 정렬을 익명 클래스, 람다, 메서드 참조로 쓴다.
public class AnonymousToLambda {
    public static void main(String[] args) {
        List<String> owners = new ArrayList<>();
        Collections.addAll(owners, "park", "kim", "choi", "lee");

        // 1. 익명 클래스: Java 7까지 쓰던 방식
        Collections.sort(owners, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });
        System.out.println("익명 클래스 : " + owners);

        // 2. 람다: 매개변수와 본문만 남긴다.
        Collections.sort(owners, (String a, String b) -> {
            return a.compareTo(b);
        });
        System.out.println("람다        : " + owners);

        // 3. 람다 줄이기: 매개변수 타입, 중괄호, return 을 생략한다.
        Collections.sort(owners, (a, b) -> b.compareTo(a));
        System.out.println("줄인 람다   : " + owners);

        // 4. 메서드 참조: 람다가 메서드 하나만 호출할 때 쓴다.
        owners.sort(String::compareTo);
        System.out.println("메서드 참조 : " + owners);
    }
}
