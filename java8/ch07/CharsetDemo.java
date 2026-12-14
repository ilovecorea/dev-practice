import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// 문자 집합을 적지 않은 코드는 JVM 의 기본 문자 집합을 쓴다. Java 8 의 기본 문자 집합은 실행 환경에 따라 다르다.
public class CharsetDemo {
    public static void main(String[] args) throws IOException {
        System.out.println("기본 문자 집합            : " + Charset.defaultCharset());

        byte[] utf8 = "입금".getBytes(StandardCharsets.UTF_8);

        // 문자 집합을 적지 않은 new String 과 getBytes 는 기본 문자 집합을 쓴다.
        System.out.println("new String(bytes)         : " + new String(utf8).equals("입금"));
        System.out.println("getBytes() 길이           : " + "입금".getBytes().length);

        // 문자 집합을 적으면 기본 문자 집합과 상관없이 결과가 같다.
        System.out.println("new String(bytes, UTF_8)  : " + new String(utf8, StandardCharsets.UTF_8).equals("입금"));

        // Files.readAllLines(path) 는 문자 집합을 적지 않아도 UTF-8 로 읽는다.
        Path file = Files.createTempFile("ch07", ".txt");
        Files.write(file, utf8);
        System.out.println("Files.readAllLines(path)  : " + Files.readAllLines(file).get(0).equals("입금"));
        Files.delete(file);
    }
}
