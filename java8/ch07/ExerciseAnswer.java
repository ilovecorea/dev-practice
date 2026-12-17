import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

// 연습 문제의 풀이
public class ExerciseAnswer {
    public static void main(String[] args) throws IOException {
        List<String> lines = Arrays.asList(
                "110-001,D,30000",
                "110-002,D,50000",
                "110-001,W,10000",
                "110-003,D,5000");

        // 1. 계좌별 거래 건수
        Map<String, Integer> count = new TreeMap<>();
        for (String line : lines) {
            count.merge(line.split(",")[0], 1, Integer::sum);
        }
        System.out.println("1. " + count);

        // 2. 계좌별 금액 목록
        Map<String, List<Long>> amounts = new TreeMap<>();
        for (String line : lines) {
            String[] f = line.split(",");
            amounts.computeIfAbsent(f[0], k -> new ArrayList<>())
                    .add(Long.parseLong(f[2]));
        }
        System.out.println("2. " + amounts);

        // 3. 끝에 빈 칸이 둘 있는 줄의 칸 수
        String withEmpty = "110-001,D,30000,,";
        System.out.println("3. " + withEmpty.split(",").length + " "
                + withEmpty.split(",", -1).length);

        // 4. 금액을 10자리로 채우고 | 로 잇는다.
        String[] f = lines.get(0).split(",");
        System.out.println("4. " + String.join("|", f[0], f[1],
                String.format("%010d", Long.parseLong(f[2]))));

        // 5. 파일에 쓰고 Files.lines 로 입금 건수를 센다.
        Path file = Files.createTempFile("ch07", ".txt");
        Files.write(file, lines, StandardCharsets.UTF_8);
        try (Stream<String> stream = Files.lines(file, StandardCharsets.UTF_8)) {
            System.out.println("5. " + stream
                    .filter(line -> line.split(",")[1].equals("D"))
                    .count());
        }
        Files.delete(file);
    }
}
