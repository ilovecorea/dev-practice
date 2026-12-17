import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// EUC-KR 로 쓴 파일을 UTF-8 로 읽으면 메서드에 따라 예외가 나거나 글자가 깨진다.
public class CharsetMismatchDemo {
    public static void main(String[] args) throws IOException {
        Path euckr = Files.createTempFile("ch07", ".txt");
        Files.write(euckr, "입금".getBytes(Charset.forName("EUC-KR")));
        System.out.println("파일 크기                "
                + Files.size(euckr) + "바이트");

        // 1. readAllLines 는 문자 집합이 맞지 않으면 예외를 던진다.
        try {
            Files.readAllLines(euckr, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            System.out.println("readAllLines(UTF_8)      MalformedInputException: "
                    + e.getMessage());
        }

        // 2. newBufferedReader 도 줄을 읽을 때 예외를 던진다.
        try (BufferedReader reader =
                     Files.newBufferedReader(euckr, StandardCharsets.UTF_8)) {
            reader.readLine();
        } catch (MalformedInputException e) {
            System.out.println("newBufferedReader(UTF_8) MalformedInputException: "
                    + e.getMessage());
        }

        // 3. new String 은 예외 없이 깨진 문자(U+FFFD)를 넣는다.
        String broken =
                new String(Files.readAllBytes(euckr), StandardCharsets.UTF_8);
        System.out.println("new String(UTF_8)        " + broken.length()
                + "자, 깨진 문자 포함 " + broken.contains("�"));

        // 4. 쓸 때와 같은 문자 집합으로 읽는다.
        System.out.println("new String(EUC-KR)       "
                + new String(Files.readAllBytes(euckr), Charset.forName("EUC-KR")));
        Files.delete(euckr);
    }
}
