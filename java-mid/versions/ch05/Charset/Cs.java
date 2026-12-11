// 중급 5편 "기본 문자 집합" 절. locale 을 C 로 지정해 UTF-8이 아닌 서버와 같은 조건을 만든다.
// Java 17은 FileReader 가 US-ASCII 로 읽어 한글이 깨지고, Java 21은 UTF-8로 읽는다.
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Cs {
    public static void main(String[] args) throws Exception {
        Path p = Files.createDirectories(Paths.get("work")).resolve("hello.txt");
        String hello = "안녕하세요";
        Files.write(p, hello.getBytes(StandardCharsets.UTF_8));
        System.out.println("default=" + Charset.defaultCharset() + " native=" + System.getProperty("native.encoding"));
        try (BufferedReader r = new BufferedReader(new FileReader(p.toFile()))) {
            String s = r.readLine();
            System.out.println("FileReader: " + hello.equals(s) + ", length=" + s.length());
        }
        String s2 = Files.readAllLines(p).get(0);
        System.out.println("Files.readAllLines: " + hello.equals(s2) + ", length=" + s2.length());
    }
}
