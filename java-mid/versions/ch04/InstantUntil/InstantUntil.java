// 중급 4편: Instant.until(Instant) (Java 23 추가, LTS 기준 Java 25)
import java.time.Duration;
import java.time.Instant;

public class InstantUntil {
    public static void main(String[] args) {
        Instant start = Instant.parse("2026-12-25T00:00:00Z");
        Instant end = Instant.parse("2026-12-25T01:30:00Z");
        System.out.println(start.until(end));
        System.out.println(Duration.between(start, end));
    }
}
