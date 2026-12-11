// 중급 4편: datesUntil, toHoursPart, LocalDate.ofInstant (Java 9 추가, LTS 기준 Java 11)
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.stream.Collectors;

public class DatesUntil {
    public static void main(String[] args) {
        LocalDate from = LocalDate.of(2026, 12, 28);
        System.out.println(from.datesUntil(LocalDate.of(2027, 1, 2)).collect(Collectors.toList()));
        System.out.println(from.datesUntil(LocalDate.of(2027, 3, 1), Period.ofMonths(1)).collect(Collectors.toList()));
        Duration d = Duration.ofSeconds(3725);
        System.out.println(d + " = " + d.toHoursPart() + "시간 " + d.toMinutesPart() + "분 " + d.toSecondsPart() + "초");
        System.out.println(LocalDate.ofInstant(Instant.parse("2026-12-24T16:00:00Z"), ZoneId.of("Asia/Seoul")));
    }
}
