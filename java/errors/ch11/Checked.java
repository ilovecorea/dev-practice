import java.nio.file.Files;
import java.nio.file.Path;
public class Checked {
    public static void main(String[] args) {
        String text = Files.readString(Path.of("none.txt"));
    }
}
