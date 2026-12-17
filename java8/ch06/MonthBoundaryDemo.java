import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

// 월초, 월말, 다음 달 1일과 다음 영업일을 구한다.
public class MonthBoundaryDemo {

    // 토요일과 일요일을 건너뛴 다음 영업일.
    // 공휴일은 따로 관리하는 휴일 정보가 있어야 한다.
    static LocalDate nextBusinessDay(LocalDate date) {
        LocalDate next = date.plusDays(1);
        while (next.getDayOfWeek() == DayOfWeek.SATURDAY
                || next.getDayOfWeek() == DayOfWeek.SUNDAY) {
            next = next.plusDays(1);
        }
        return next;
    }

    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 2, 10);
        System.out.println("월초: " + date.withDayOfMonth(1));
        System.out.println("월말: "
                + date.with(TemporalAdjusters.lastDayOfMonth()));
        System.out.println("다음 달 1일: "
                + date.with(TemporalAdjusters.firstDayOfNextMonth()));
        System.out.println("그 달의 일수: " + date.lengthOfMonth());

        LocalDate friday = LocalDate.of(2024, 3, 1);
        System.out.println("금요일의 다음 영업일: " + friday.getDayOfWeek()
                + " -> " + nextBusinessDay(friday));
        LocalDate monday = LocalDate.of(2024, 3, 4);
        System.out.println("월요일의 다음 영업일: " + monday.getDayOfWeek()
                + " -> " + nextBusinessDay(monday));
    }
}
