// 중급 1편 "익명 클래스와 람다식의 컴파일 결과" 절.
// javap 로 바이트코드를 출력하면, 람다식 본문이 private static 메서드 lambda$main$0 으로 옮겨지고
// 람다식 자리에 invokedynamic 명령이 들어간 것을 볼 수 있다.
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Lam {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(Arrays.asList("Park", "Kim", "Seo-yeon", "Lee"));
        names.sort((a, b) -> Integer.compare(a.length(), b.length()));
        System.out.println(names);
    }
}
