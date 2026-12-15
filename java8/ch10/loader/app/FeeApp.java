import com.example.lib.Fee;

// 라이브러리 2.0으로 컴파일한 앱. 실행할 때 1.0이 먼저 읽히면 NoSuchMethodError 가 발생한다.
public class FeeApp {

    public static void main(String[] args) {
        System.out.println("수수료 = " + Fee.calc(50_000L, 20));
    }
}
