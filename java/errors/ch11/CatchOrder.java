// 11편 「검사 예외와 비검사 예외」
// 상위 클래스 IOException 을 먼저 적으면, 하위 클래스 NoSuchFileException 의 catch 는 실행될 수 없다.
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class CatchOrder {
    public static void main(String[] args) {
        try {
            System.out.println(Files.readString(Path.of("none.txt")));
        } catch (IOException e) {
            System.out.println("io: " + e);
        } catch (NoSuchFileException e) {
            System.out.println("no file: " + e.getMessage());
        }
    }
}
