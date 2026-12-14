import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Java 9 이후에 추가된 API. 문법은 Java 8과 같지만 메서드가 Java 8에 없다.
public class ApiDemo {
    public static void main(String[] args) throws Exception {
        List<String> codes = List.of("D", "W", "T");
        Map<String, String> labels = Map.of("D", "입금", "W", "출금");
        System.out.println(codes + " " + labels.get("D"));

        String memo = "  ";
        System.out.println("isBlank = " + memo.isBlank());
        System.out.println("repeat = " + "=".repeat(10));
        System.out.println("strip = [" + "  kim  ".strip() + "]");

        Optional<String> owner = Optional.empty();
        System.out.println("isEmpty = " + owner.isEmpty());

        List<Integer> lengths = codes.stream().map(String::length).toList();
        System.out.println("lengths = " + lengths);

        Path file = Files.createTempFile("api", ".txt");
        Files.writeString(file, "110-001\n110-002\n");
        System.out.println("readString = " + Files.readString(file).length());
        Files.delete(file);
    }
}
