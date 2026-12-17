import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;

// 날짜의 필드를 읽고, 불변인지 확인하고, 기간을 구한다.
public class DateFieldDemo {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 2, 28);

        System.out.println("요일: " + date.getDayOfWeek() + " "
                + (date.getDayOfWeek() == DayOfWeek.WEDNESDAY));
        System.out.println("윤년: " + date.isLeapYear());
        System.out.println("월(1부터): " + date.getMonthValue());

        // 모든 타입은 불변이다. plusDays 는 새 객체를 반환한다.
        date.plusDays(2);
        System.out.println("반환값을 받지 않음: " + date);
        LocalDate next = date.plusDays(2);
        System.out.println("plusDays(2): " + next + ", 원래 값 " + date);

        Period period = Period.between(LocalDate.of(2024, 1, 31),
                LocalDate.of(2024, 3, 1));
        Duration duration = Duration.between(LocalTime.of(9, 0),
                LocalTime.of(16, 30));
        System.out.println("Period: " + period + " = " + period.getMonths()
                + "개월 " + period.getDays() + "일");
        System.out.println("Duration: " + duration + " = "
                + duration.toMinutes() + "분");
    }
}
