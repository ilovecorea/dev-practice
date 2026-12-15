import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

// 6편: -Xlog:gc:stdout:time 으로 남긴 GC 로그에서 멈춤(Pause) 줄만 골라 횟수, 합계, 평균, 최대 멈춤 시간과
// GC 뒤 힙 사용량을 출력한다. 시작 시각과 끝 시각(HH:mm:ss)을 주면 그 사이의 기록만 센다.
// 사용법: java scripts/GcSummary.java <로그 파일> [시작 시각] [끝 시각]
public class GcSummary {
    // 예) [2026-12-13T22:10:01.123+0900] GC(5) Pause Young (Allocation Failure) 150M->20M(512M) 3.456ms
    static final Pattern LINE = Pattern.compile(
            "\\[\\d{4}-\\d\\d-\\d\\dT(\\d\\d:\\d\\d:\\d\\d)\\.\\d+.*?\\] GC\\(\\d+\\) (Pause \\S+).*? (\\d+)M->(\\d+)M\\((\\d+)M\\) ([\\d.]+)ms");

    public static void main(String[] args) throws Exception {
        String from = args.length > 1 ? args[1] : "00:00:00";
        String to = args.length > 2 ? args[2] : "99:99:99";
        Map<String, List<double[]>> byType = new TreeMap<>();   // 종류별 {멈춤 ms, GC 뒤 MB, 힙 크기 MB}
        String first = null, last = null;
        for (String line : Files.readAllLines(Path.of(args[0]))) {
            Matcher m = LINE.matcher(line);
            if (!m.find()) continue;
            String time = m.group(1);
            if (time.compareTo(from) < 0 || time.compareTo(to) >= 0) continue;
            if (first == null) first = time;
            last = time;
            byType.computeIfAbsent(m.group(2), k -> new ArrayList<>()).add(new double[] {
                    Double.parseDouble(m.group(6)), Double.parseDouble(m.group(4)), Double.parseDouble(m.group(5))});
        }
        System.out.printf("구간 %s ~ %s%n", first, last);
        byType.forEach((type, list) -> {
            DoubleSummaryStatistics pause = list.stream().mapToDouble(r -> r[0]).summaryStatistics();
            DoubleSummaryStatistics after = list.stream().mapToDouble(r -> r[1]).summaryStatistics();
            System.out.printf("%-12s %6d회  합계 %8.1f ms  평균 %6.2f ms  최대 %7.2f ms  GC 뒤 힙 평균 %5.0f MB, 최대 %5.0f MB (힙 %4.0f MB)%n",
                    type, pause.getCount(), pause.getSum(), pause.getAverage(), pause.getMax(),
                    after.getAverage(), after.getMax(), list.get(list.size() - 1)[2]);
        });
    }
}
