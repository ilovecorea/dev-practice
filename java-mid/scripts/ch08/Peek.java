// 중급 8편 "JDK 내부 API의 캡슐화" 절.
// 리플렉션으로 String 의 private 필드 hash 를 읽는다.
//   Java 8       hash = 3254818
//   Java 11      경고 5줄을 출력한 뒤 hash = 3254818
//   Java 17 이상  setAccessible 에서 InaccessibleObjectException
// Java 17 이상에서 임시로 실행하려면 필요한 패키지만 연다.
//   javac -d out Peek.java
//   java --add-opens java.base/java.lang=ALL-UNNAMED -cp out Peek
import java.lang.reflect.Field;

public class Peek {
    public static void main(String[] args) throws Exception {
        Field f = String.class.getDeclaredField("hash");
        f.setAccessible(true);
        String s = "java";
        s.hashCode();
        System.out.println("hash = " + f.get(s));
    }
}
