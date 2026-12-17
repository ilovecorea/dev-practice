import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

// 날짜, 시간, 시간대, 시각 타입을 차례로 만든다.
// 실행할 때마다 출력이 같도록 날짜를 고정했다.
public class DateTypeDemo {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 2, 28);
        LocalTime time = LocalTime.of(16, 30);
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        ZonedDateTime zoned = dateTime.atZone(ZoneId.of("Asia/Seoul"));
        Instant instant = zoned.toInstant();

        System.out.println("LocalDate: " + date);
        System.out.println("LocalTime: " + time);
        System.out.println("LocalDateTime: " + dateTime);
        System.out.println("ZonedDateTime: " + zoned);
        System.out.println("Instant: " + instant);
        System.out.println("뉴욕 시각: "
                + zoned.withZoneSameInstant(ZoneId.of("America/New_York")));
    }
}
