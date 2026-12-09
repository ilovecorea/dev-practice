import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 결함 관리대장(CSV)을 읽어 등급별, 단계별, 상태별 지표를 출력한다. 실행: java tools/DefectReport.java docs/defects.csv 2026-12-09 */
public class DefectReport {

    record Defect(String id, String stage, String severity, String status, LocalDate found, LocalDate fixed, int reopened) {
        /** 개발자가 고쳤거나(조치완료) 테스트 담당자가 확인까지 마친(종료) 결함이면 참이다. */
        boolean resolved() {
            return status.equals("조치완료") || status.equals("종료");
        }
    }

    static final List<String> SEVERITIES = List.of("치명", "높음", "보통", "낮음");
    static final List<String> STAGES = List.of("단위", "통합", "시나리오", "인수");

    public static void main(String[] args) throws Exception {
        LocalDate today = LocalDate.parse(args[1]);
        List<Defect> defects = Files.readAllLines(Path.of(args[0])).stream()
                .filter(l -> !l.isBlank() && !l.startsWith("#"))
                .map(l -> l.split(",", -1))
                .map(c -> new Defect(c[0].strip(), c[2].strip(), c[3].strip(), c[4].strip(),
                        LocalDate.parse(c[5].strip()),
                        c[6].isBlank() ? null : LocalDate.parse(c[6].strip()),
                        Integer.parseInt(c[7].strip())))
                .toList();

        System.out.println("기준일 " + today + ", 전체 결함 " + defects.size() + "건");
        System.out.println();
        System.out.println("등급   발견  조치  미조치  조치율");
        for (String s : SEVERITIES) {
            List<Defect> d = defects.stream().filter(x -> x.severity().equals(s)).toList();
            long done = d.stream().filter(Defect::resolved).count();
            System.out.printf("%-4s %5d %5d %7d %6.0f%%%n", s, d.size(), done, d.size() - done,
                    d.isEmpty() ? 100.0 : done * 100.0 / d.size());
        }
        long done = defects.stream().filter(Defect::resolved).count();
        System.out.printf("%-4s %5d %5d %7d %6.0f%%%n", "합계", defects.size(), done, defects.size() - done,
                done * 100.0 / defects.size());

        System.out.println();
        Map<String, Long> byStage = new LinkedHashMap<>();
        STAGES.forEach(s -> byStage.put(s, defects.stream().filter(x -> x.stage().equals(s)).count()));
        System.out.println("발견 단계별 건수: " + byStage);

        System.out.println();
        System.out.println("미조치 결함(발견 후 경과 일수)");
        defects.stream().filter(x -> !x.resolved())
                .forEach(x -> System.out.printf("  %s %s %s %d일%n", x.id(), x.severity(), x.status(),
                        ChronoUnit.DAYS.between(x.found(), today)));

        double avgDays = defects.stream().filter(x -> x.fixed() != null)
                .mapToLong(x -> ChronoUnit.DAYS.between(x.found(), x.fixed())).average().orElse(0);
        long reopened = defects.stream().filter(x -> x.reopened() > 0).count();
        System.out.println();
        System.out.printf("평균 조치 일수 %.1f일, 재발 결함 %d건(%.0f%%)%n", avgDays, reopened, reopened * 100.0 / defects.size());

        // 완료 기준: 치명, 높음 등급은 재시험까지 마쳐 종료된 결함만 인정한다. 기준을 충족하지 못하면 종료 코드 1로 끝낸다.
        long blocking = defects.stream()
                .filter(x -> !x.status().equals("종료") && (x.severity().equals("치명") || x.severity().equals("높음")))
                .count();
        System.out.println();
        System.out.println("완료 기준(치명, 높음 미종료 0건): " + (blocking == 0 ? "충족" : "미충족 " + blocking + "건"));
        if (blocking > 0) {
            System.exit(1);
        }
    }
}
