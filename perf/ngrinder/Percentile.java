import java.nio.file.*;
import java.util.*;

// nGrinder 스크립트가 남긴 응답 시간 파일(거래 이름,마이크로초)을 모아 거래별 백분위를 출력한다.
// 사용법: java Percentile.java <파일이 있는 폴더> [앞에서 버릴 비율(%)]
public class Percentile {
    public static void main(String[] args) throws Exception {
        double skip = args.length > 1 ? Double.parseDouble(args[1]) : 0;
        Map<String, List<Long>> times = new TreeMap<>();
        try (var files = Files.list(Path.of(args[0]))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".csv")).toList()) {
                List<String> lines = Files.readAllLines(f);
                int from = (int) (lines.size() * skip / 100); // 스레드마다 앞부분(워밍업 구간)을 버린다
                for (String line : lines.subList(from, lines.size())) {
                    String[] c = line.split(",");
                    times.computeIfAbsent(c[0], k -> new ArrayList<>()).add(Long.parseLong(c[1]));
                }
            }
        }
        times.forEach((name, list) -> {
            Collections.sort(list);
            double avg = list.stream().mapToLong(Long::longValue).average().orElse(0) / 1000;
            System.out.printf("%-8s %7d건  평균 %6.1f  p50 %6.1f  p90 %6.1f  p95 %6.1f  p99 %6.1f  최대 %7.1f ms%n",
                    name, list.size(), avg, pct(list, 50), pct(list, 90), pct(list, 95), pct(list, 99),
                    list.get(list.size() - 1) / 1000.0);
        });
    }

    // nearest-rank 방식: 정렬한 값에서 ceil(p/100 × n)번째 값
    static double pct(List<Long> sorted, double p) {
        int rank = (int) Math.ceil(p / 100 * sorted.size());
        return sorted.get(Math.max(rank, 1) - 1) / 1000.0;
    }
}
