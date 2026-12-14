import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

// 만기일, 일수, 월말, 영업일 계산
public class DateCalcDemo {

    // 토요일과 일요일을 건너뛴 다음 영업일. 공휴일은 따로 관리하는 휴일 정보가 있어야 한다.
    static LocalDate nextBusinessDay(LocalDate date) {
        LocalDate next = date.plusDays(1);
        while (next.getDayOfWeek() == DayOfWeek.SATURDAY || next.getDayOfWeek() == DayOfWeek.SUNDAY) {
            next = next.plusDays(1);
        }
        return next;
    }

    public static void main(String[] args) {
        // 1. 월말에 개월을 더하면 그 달의 마지막 날로 맞춰진다.
        LocalDate jan31 = LocalDate.of(2024, 1, 31);
        System.out.println("1/31 + 1개월          : " + jan31.plusMonths(1));
        System.out.println("1/31 + 1개월 + 1개월  : " + jan31.plusMonths(1).plusMonths(1));
        System.out.println("1/31 + 2개월          : " + jan31.plusMonths(2));
        System.out.println("2023-01-31 + 1개월    : " + LocalDate.of(2023, 1, 31).plusMonths(1));

        // 2. 두 날짜 사이의 일수: 시작일은 넣고 종료일은 뺀다.
        LocalDate start = LocalDate.of(2024, 1, 15);
        LocalDate end = LocalDate.of(2024, 7, 15);
        System.out.println("일수(DAYS.between)    : " + ChronoUnit.DAYS.between(start, end));
        System.out.println("개월(MONTHS.between)  : " + ChronoUnit.MONTHS.between(start, end));
        System.out.println("종료일 포함 일수      : " + (ChronoUnit.DAYS.between(start, end) + 1));

        // 3. 월초, 월말, 다음 달 1일
        LocalDate date = LocalDate.of(2024, 2, 10);
        System.out.println("월초                  : " + date.withDayOfMonth(1));
        System.out.println("월말                  : " + date.with(TemporalAdjusters.lastDayOfMonth()));
        System.out.println("다음 달 1일           : " + date.with(TemporalAdjusters.firstDayOfNextMonth()));
        System.out.println("그 달의 일수          : " + date.lengthOfMonth());

        // 4. 날짜 비교: isBefore, isAfter, equals
        System.out.println("만기 지남             : " + LocalDate.of(2024, 7, 16).isAfter(end));
        System.out.println("만기일 당일           : " + LocalDate.of(2024, 7, 15).isAfter(end));

        // 5. 다음 영업일(주말만 건너뜀)
        LocalDate friday = LocalDate.of(2024, 3, 1);
        System.out.println("금요일의 다음 영업일  : " + friday.getDayOfWeek() + " → " + nextBusinessDay(friday));
    }
}
