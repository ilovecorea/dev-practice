// 중급 2편 "값 기반 클래스" 절.
// Optional 객체로 synchronized 블록을 만들면 Java 17 이상의 컴파일러가 경고를 출력한다(JEP 390).
// 경고 앞의 분류 이름은 Java 17과 21에서 [synchronization], Java 25에서 [identity] 다.
import java.io.Serializable;
import java.util.Optional;

public class SyncOnOptional {
    public static void main(String[] args) {
        Optional<String> a = Optional.of("Kim");
        Optional<String> b = Optional.of("Kim");
        System.out.println(a.equals(b));
        System.out.println(Serializable.class.isAssignableFrom(Optional.class));
        synchronized (a) {
            System.out.println("locked");
        }
    }
}
