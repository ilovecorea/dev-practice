import java.util.ArrayList;
import java.util.List;

// -Xlint:unchecked 로 컴파일하면 raw 타입 경고의 위치가 출력된다.
public class UncheckedWarn {

    static List load() {
        return new ArrayList();
    }

    public static void main(String[] args) {
        List<String> names = load();
        List raw = names;
        raw.add("110-001");
    }
}
