import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// 두 날짜 사이의 일수와 개월 수를 구하고, 만기일을 비교한다.
public class DaysBetweenDemo {
    public static void main(String[] args) {
        LocalDate start = LocalDate.of(2024, 1, 15);
        LocalDate end = LocalDate.of(2024, 7, 15);

        // 시작일은 세고 종료일은 세지 않는다.
        System.out.println("일수(DAYS.between): "
                + ChronoUnit.DAYS.between(start, end));
        System.out.println("종료일 포함 일수: "
                + (ChronoUnit.DAYS.between(start, end) + 1));
        System.out.println("개월(MONTHS.between): "
                + ChronoUnit.MONTHS.between(start, end));
        System.out.println("하루 모자란 개월: "
                + ChronoUnit.MONTHS.between(start, end.minusDays(1)));

        // isAfter 는 같은 날짜에 false 를 반환한다.
        System.out.println("7/16 isAfter 만기일: "
                + LocalDate.of(2024, 7, 16).isAfter(end));
        System.out.println("7/15 isAfter 만기일: "
                + LocalDate.of(2024, 7, 15).isAfter(end));
        System.out.println("7/15 !isBefore 만기일: "
                + !LocalDate.of(2024, 7, 15).isBefore(end));
    }
}
