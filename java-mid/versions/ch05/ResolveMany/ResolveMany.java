// 중급 5편: Path.resolve(이름, 이름...) 와 Reader.readAllLines (LTS 기준 Java 25)
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResolveMany {
    public static void main(String[] args) throws Exception {
        Path p = Path.of("work").resolve("data", "logs", "app.log");
        System.out.println(p);
        Files.createDirectories(p.getParent());
        Files.writeString(p, "a\nb\nc\n");
        try (Reader r = Files.newBufferedReader(p)) {
            System.out.println(r.readAllLines());
        }
    }
}
