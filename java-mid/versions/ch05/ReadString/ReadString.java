// 중급 5편: Path.of, Files.writeString, Files.readString (Java 11)
import java.nio.file.Files;
import java.nio.file.Path;

public class ReadString {
    public static void main(String[] args) throws Exception {
        Path p = Path.of("work", "note.txt");
        Files.createDirectories(p.getParent());
        Files.writeString(p, "첫 줄\n둘째 줄\n");
        String text = Files.readString(p);
        System.out.println(text.lines().count() + "줄, " + text.length() + "자, " + Files.size(p) + " bytes");
    }
}
