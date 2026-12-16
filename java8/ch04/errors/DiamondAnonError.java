import java.util.Comparator;

// Java 8에서는 익명 클래스에 다이아몬드 연산자를 쓸 수 없다.
public class DiamondAnonError {
    Comparator<String> byLength = new Comparator<>() {
        @Override
        public int compare(String a, String b) {
            return Integer.compare(a.length(), b.length());
        }
    };
}
