// 중급 1편 "변수 캡처" 절.
// 람다식 안에서 바깥 지역 변수의 값을 바꾸면 컴파일 오류가 발생한다.
import java.util.Arrays;
import java.util.List;

public class CaptureCount {
    public static void main(String[] args) {
        int count = 0;
        List<String> names = Arrays.asList("Kim", "Lee");
        names.forEach(n -> count++);
    }
}
