import java.nio.file.*;
import java.util.*;

// think.groovy가 남긴 응답 시간 파일(끝난 시각 ms,거래 이름,마이크로초)을 시간 구간별로 묶어
// 구간마다 요청 수, TPS, 평균, p95, p99를 출력하고, 마지막 줄에 지정한 범위 전체의 값을 출력한다.
// 사용법: java Timeline.java <폴더> [구간 초(기본 10)] [거래 이름 또는 all(기본)] [시작 초] [끝 초]
// 시작 초와 끝 초는 첫 기록부터 센 시간이고, 끝 초는 포함하지 않는다.
public class Timeline {
    public static void main(String[] args) throws Exception {
        int sec = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        String only = args.length > 2 && !args[2].equals("all") ? args[2] : null;
        long from = args.length > 3 ? Long.parseLong(args[3]) : 0;
        long to = args.length > 4 ? Long.parseLong(args[4]) : Long.MAX_VALUE;
        List<long[]> rows = new ArrayList<>();   // {끝난 시각 ms, 마이크로초}
        try (var files = Files.list(Path.of(args[0]))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".csv")).toList()) {
                for (String line : Files.readAllLines(f)) {
                    String[] c = line.split(",");
                    if (only != null && !only.equals(c[1])) continue;
                    rows.add(new long[] {Long.parseLong(c[0]), Long.parseLong(c[2])});
                }
            }
        }
        long first = rows.stream().mapToLong(r -> r[0]).min().orElse(0) / 1000;
        TreeMap<Long, List<Long>> bins = new TreeMap<>();
        List<Long> range = new ArrayList<>();
        for (long[] r : rows) {
            long s = r[0] / 1000 - first;
            if (s < from || s >= to) continue;
            bins.computeIfAbsent((s - from) / sec * sec + from, k -> new ArrayList<>()).add(r[1]);
            range.add(r[1]);
        }
        System.out.println("  초     요청     TPS   평균(ms)  p95(ms)  p99(ms)");
        bins.forEach((s, list) -> print(String.format("%4d", s), list, sec));
        long end = to == Long.MAX_VALUE ? (bins.isEmpty() ? from + 1 : bins.lastKey() + sec) : to;
        print("합계", range, Math.max(end - from, 1));
    }

    static void print(String label, List<Long> list, long sec) {
        Collections.sort(list);
        double avg = list.stream().mapToLong(Long::longValue).average().orElse(0) / 1000;
        System.out.printf("%s %8d %7.1f %9.1f %8.1f %8.1f%n", label, list.size(),
                list.size() / (double) sec, avg, pct(list, 95), pct(list, 99));
    }

    // nearest-rank 방식: 정렬한 값에서 ceil(p/100 × n)번째 값
    static double pct(List<Long> sorted, double p) {
        if (sorted.isEmpty()) return 0;
        int rank = (int) Math.ceil(p / 100 * sorted.size());
        return sorted.get(Math.max(rank, 1) - 1) / 1000.0;
    }
}
