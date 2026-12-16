import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// 같은 정렬(이름 길이 순)을 익명 클래스, 람다, 줄인 람다, 메서드 참조로 쓴다.
// 단계마다 처음 목록을 복사해 정렬하므로, 네 줄의 결과가 모두 같아야 한다.
public class AnonymousToLambda {
    public static void main(String[] args) {
        List<String> original = Arrays.asList("park", "kim", "choi", "lee");
        System.out.println("정렬 전     : " + original);

        // 1. 익명 클래스: Java 7까지 쓰던 방식
        List<String> owners = new ArrayList<>(original);
        Collections.sort(owners, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });
        System.out.println("익명 클래스 : " + owners);

        // 2. 람다: 매개변수와 본문만 남긴다.
        owners = new ArrayList<>(original);
        Collections.sort(owners, (String a, String b) -> {
            return Integer.compare(a.length(), b.length());
        });
        System.out.println("람다        : " + owners);

        // 3. 람다 줄이기: 매개변수 타입, 중괄호, return 을 생략한다.
        owners = new ArrayList<>(original);
        Collections.sort(owners, (a, b) -> Integer.compare(a.length(), b.length()));
        System.out.println("줄인 람다   : " + owners);

        // 4. 메서드 참조: 길이를 꺼내는 람다 s -> s.length() 를 String::length 로 줄인다.
        owners = new ArrayList<>(original);
        owners.sort(Comparator.comparingInt(String::length));
        System.out.println("메서드 참조 : " + owners);
    }
}
