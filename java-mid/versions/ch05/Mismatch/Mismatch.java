// 중급 5편: Files.mismatch (Java 12 추가, LTS 기준 Java 17)
import java.nio.file.Files;
import java.nio.file.Path;

public class Mismatch {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createDirectories(Path.of("work"));
        Path a = Files.writeString(dir.resolve("v1.txt"), "hello world");
        Path b = Files.writeString(dir.resolve("v2.txt"), "hello java");
        Path c = Files.writeString(dir.resolve("v3.txt"), "hello world");
        System.out.println(Files.mismatch(a, b) + " " + Files.mismatch(a, c));
    }
}
