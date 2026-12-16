import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// 컴파일러는 값을 받는 쪽의 타입을 보고 <> 의 타입 인자를 채운다.
public class DiamondDemo {
    // 반환문: 반환 타입 List<String> 을 보고 채운다.
    static List<String> emptyNames() {
        return new ArrayList<>();
    }

    static int count(List<String> names) {
        return names.size();
    }

    public static void main(String[] args) {
        // 1. 변수 선언: 선언한 타입 List<String> 을 보고 채운다.
        List<String> owners = new ArrayList<>();

        // 2. 대입: 이미 선언한 owners 의 타입을 보고 채운다.
        owners = new ArrayList<>(Arrays.asList("park", "kim"));
        System.out.println("대입     : " + owners);

        // 3. 메서드 인자: 매개변수 타입 List<String> 을 보고 채운다. Java 8부터 추론할 수 있다.
        System.out.println("인자     : " + count(new ArrayList<>()));

        // 4. 반환문
        System.out.println("반환     : " + emptyNames());
    }
}
