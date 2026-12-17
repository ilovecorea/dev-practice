import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// 닫지 않은 파일은 GC 뒤 finalize 가 close 를 호출할 때까지 열린 채 남아,
// 파일 디스크립터가 바닥나면 IOException 이 발생한다.
public class LeakDemo {

    static String firstLineLeak(Path p) throws IOException {
        BufferedReader r = new BufferedReader(new FileReader(p.toFile()));
        return r.readLine();                       // close 를 호출하지 않는다
    }

    static String firstLine(Path p) throws IOException {
        try (BufferedReader r = new BufferedReader(new FileReader(p.toFile()))) {
            // 블록을 나갈 때 close 가 호출된다
            return r.readLine();
        }
    }

    public static void main(String[] args) throws IOException {
        Path p = Paths.get("out", "rate.txt");
        Files.write(p, "DEP01,3.5".getBytes("UTF-8"));
        boolean leak = args.length > 0 && args[0].equals("leak");

        int i = 0;
        try {
            for (; i < 2000; i++) {
                if (leak) {
                    firstLineLeak(p);
                } else {
                    firstLine(p);
                }
            }
            System.out.println((leak ? "닫지 않음" : "try-with-resources")
                    + ": " + i + "번 모두 읽음");
        } catch (IOException e) {
            System.out.println((leak ? "닫지 않음" : "try-with-resources")
                    + ": " + i + "번째에서 " + e);
        }
    }
}
