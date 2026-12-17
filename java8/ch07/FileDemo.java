import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Files.readString, writeString (Java 11) 을 Java 8 코드로 대체하고,
// 파일을 줄 단위로 읽는다.
public class FileDemo {
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("ch07");
        Path file = dir.resolve("tx.txt");

        // 1. writeString 대신: 문자열을 바이트로 바꿔 쓴다. 문자 집합을 적는다.
        Files.write(file, "110-001,입금,30000\n".getBytes(StandardCharsets.UTF_8));
        // 줄 목록을 이어 쓴다.
        Files.write(file, Arrays.asList("110-002,출금,20000", "110-003,입금,5000"),
                StandardCharsets.UTF_8, StandardOpenOption.APPEND);

        // 2. readString 대신
        String content =
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        System.out.println("readAllBytes: " + content.length() + "자, "
                + Files.size(file) + "바이트");

        // 3. 줄 단위로 모두 읽기
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        System.out.println("readAllLines: " + lines.size() + "줄, 첫 줄 "
                + lines.get(0));

        // 4. 큰 파일은 Files.lines 로 한 줄씩 읽는다.
        //    스트림을 닫아야 파일이 닫힌다.
        try (Stream<String> stream = Files.lines(file, StandardCharsets.UTF_8)) {
            List<String> deposits = stream.filter(line -> line.contains("입금"))
                    .map(line -> line.split(",")[0])
                    .collect(Collectors.toList());
            System.out.println("Files.lines: " + deposits);
        }

        // 5. BufferedReader 와 BufferedWriter
        Path out = dir.resolve("out.txt");
        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8);
             BufferedWriter writer =
                     Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line.toUpperCase());
                writer.newLine();
            }
        }
        System.out.println("BufferedWriter: " + Files.size(out) + "바이트");

        // 6. 실습 파일을 지운다. Files.list 도 닫아야 한다.
        try (Stream<Path> files = Files.list(dir)) {
            for (Path p : files.collect(Collectors.toList())) {
                Files.delete(p);
            }
        }
        Files.delete(dir);
        System.out.println("정리: " + Files.exists(dir));
    }
}
