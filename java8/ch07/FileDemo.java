import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Files.readString, writeString (Java 11), InputStream.readAllBytes, transferTo (Java 9) 를 Java 8 코드로 대체한다.
public class FileDemo {

    // InputStream.readAllBytes 대신
    static byte[] readAllBytes(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        copy(in, out);
        return out.toByteArray();
    }

    // InputStream.transferTo 대신
    static long copy(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8192];
        long total = 0;
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
            total += n;
        }
        return total;
    }

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("ch07");
        Path file = dir.resolve("tx.txt");

        // 1. writeString 대신: 문자열을 바이트로 바꿔 쓴다. 문자 집합을 적는다.
        Files.write(file, "110-001,입금,30000\n".getBytes(StandardCharsets.UTF_8));
        // 줄 목록을 이어 쓴다.
        Files.write(file, Arrays.asList("110-002,출금,20000", "110-003,입금,5000"),
                StandardCharsets.UTF_8, StandardOpenOption.APPEND);

        // 2. readString 대신
        String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        System.out.println("readAllBytes   : " + content.length() + "자");

        // 3. 줄 단위로 모두 읽기
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        System.out.println("readAllLines   : " + lines.size() + "줄, 첫 줄 " + lines.get(0));

        // 4. 큰 파일은 Files.lines 로 한 줄씩 읽는다. 스트림을 닫아야 파일이 닫힌다.
        try (Stream<String> stream = Files.lines(file, StandardCharsets.UTF_8)) {
            List<String> deposits = stream.filter(line -> line.contains("입금"))
                    .map(line -> line.split(",")[0])
                    .collect(Collectors.toList());
            System.out.println("Files.lines    : " + deposits);
        }

        // 5. BufferedReader 와 BufferedWriter
        Path out = dir.resolve("out.txt");
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line.toUpperCase());
                writer.newLine();
            }
        }
        System.out.println("BufferedWriter : " + Files.size(out) + "바이트");

        // 6. InputStream 을 모두 읽기, 다른 스트림으로 복사하기
        try (InputStream in = Files.newInputStream(file)) {
            System.out.println("readAllBytes() : " + readAllBytes(in).length + "바이트");
        }
        Path copied = dir.resolve("copy.txt");
        try (InputStream in = Files.newInputStream(file);
             OutputStream os = Files.newOutputStream(copied)) {
            System.out.println("transferTo     : " + copy(in, os) + "바이트");
        }

        // 7. 문자 집합이 다르면: EUC-KR 로 쓴 파일을 UTF-8 로 읽는다.
        Path euckr = dir.resolve("euckr.txt");
        Files.write(euckr, "입금".getBytes(Charset.forName("EUC-KR")));
        try {
            Files.readAllLines(euckr, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            System.out.println("readAllLines   : MalformedInputException: " + e.getMessage());
        }
        String broken = new String(Files.readAllBytes(euckr), StandardCharsets.UTF_8);
        System.out.println("new String     : 예외 없이 " + broken.length() + "자, 깨진 문자 포함 " + broken.contains("�"));
        System.out.println("EUC-KR 로 읽기 : " + new String(Files.readAllBytes(euckr), Charset.forName("EUC-KR")));

        // 8. 실습 파일을 지운다. Files.list 도 닫아야 한다.
        try (Stream<Path> files = Files.list(dir)) {
            for (Path p : files.collect(Collectors.toList())) {
                Files.delete(p);
            }
        }
        Files.delete(dir);
        System.out.println("정리           : " + Files.exists(dir));
    }
}
