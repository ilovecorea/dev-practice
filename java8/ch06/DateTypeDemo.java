import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

// java.time 의 타입을 하나씩 만든다. 실행할 때마다 출력이 같도록 날짜를 고정했다.
public class DateTypeDemo {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 2, 28);
        LocalTime time = LocalTime.of(16, 30);
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        ZoneId seoul = ZoneId.of("Asia/Seoul");
        ZonedDateTime zoned = dateTime.atZone(seoul);
        Instant instant = zoned.toInstant();

        System.out.println("LocalDate     : " + date);
        System.out.println("LocalTime     : " + time);
        System.out.println("LocalDateTime : " + dateTime);
        System.out.println("ZonedDateTime : " + zoned);
        System.out.println("Instant       : " + instant);
        System.out.println("뉴욕 시각     : " + zoned.withZoneSameInstant(ZoneId.of("America/New_York")));

        System.out.println("요일          : " + date.getDayOfWeek() + " " + (date.getDayOfWeek() == DayOfWeek.WEDNESDAY));
        System.out.println("윤년          : " + date.isLeapYear());
        System.out.println("월(1부터)     : " + date.getMonthValue());

        // 모든 타입은 불변이다. plusDays 는 새 객체를 반환한다.
        LocalDate next = date.plusDays(2);
        System.out.println("plusDays(2)   : " + next + ", 원래 값 " + date);

        Period period = Period.between(LocalDate.of(2024, 1, 31), LocalDate.of(2024, 3, 1));
        Duration duration = Duration.between(LocalTime.of(9, 0), LocalTime.of(16, 30));
        System.out.println("Period        : " + period + " = " + period.getMonths() + "개월 " + period.getDays() + "일");
        System.out.println("Duration      : " + duration + " = " + duration.toMinutes() + "분");
    }
}
