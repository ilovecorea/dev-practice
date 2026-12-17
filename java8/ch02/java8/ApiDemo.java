import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

// Java 8에 있는 API로 같은 결과를 낸다.
public class ApiDemo {
    public static void main(String[] args) throws Exception {
        // List.of → Arrays.asList 를 unmodifiableList 로 감싼다.
        List<String> codes =
                Collections.unmodifiableList(Arrays.asList("D", "W", "T"));
        // Map.of → HashMap 에 넣고 unmodifiableMap 으로 감싼다.
        Map<String, String> map = new HashMap<>();
        map.put("D", "입금");
        map.put("W", "출금");
        Map<String, String> labels = Collections.unmodifiableMap(map);
        System.out.println(codes + " " + labels.get("D"));

        String memo = "  ";
        // isBlank → trim 한 뒤 isEmpty
        System.out.println("isBlank = " + memo.trim().isEmpty());
        // repeat → 반복문으로 StringBuilder 에 붙인다.
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            line.append("=");
        }
        System.out.println("repeat = " + line);
        // strip → trim
        System.out.println("strip = [" + "  kim  ".trim() + "]");

        Optional<String> owner = Optional.empty();
        // isEmpty → !isPresent
        System.out.println("isEmpty = " + !owner.isPresent());

        // Stream.toList → collect(Collectors.toList())
        List<Integer> lengths = codes.stream()
                .map(String::length)
                .collect(Collectors.toList());
        System.out.println("lengths = " + lengths);

        Path file = Files.createTempFile("api", ".txt");
        // writeString → 문자열을 바이트로 바꿔 write
        Files.write(file, "110-001\n110-002\n".getBytes(StandardCharsets.UTF_8));
        // readString → readAllBytes 로 읽어 문자열로 바꾼다.
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        System.out.println("readString = " + text.length());
        Files.delete(file);
    }
}
