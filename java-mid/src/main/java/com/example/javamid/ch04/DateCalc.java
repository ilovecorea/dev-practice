package com.example.javamid.ch04;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

/**
 * 중급 4편 "날짜 계산" 절.
 *  - plusMonths: 1월 31일에 한 달을 더하면 2월의 마지막 날이 된다. 예외는 발생하지 않는다.
 *  - Period.between: 두 날짜 사이를 년, 월, 일로 구한다. ChronoUnit.DAYS.between 은 전체 일수를 구한다.
 *  - TemporalAdjusters: 그 달의 마지막 날, 다음 월요일 같은 날짜를 구한다.
 */
public class DateCalc {
    public static void main(String[] args) {
        LocalDate jan31 = LocalDate.of(2026, 1, 31);
        System.out.println(jan31.plusMonths(1));
        LocalDate join = LocalDate.of(2024, 3, 15);
        LocalDate today = LocalDate.of(2026, 12, 8);
        Period p = Period.between(join, today);
        System.out.println(p + " = " + p.getYears() + "년 " + p.getMonths() + "개월 " + p.getDays() + "일");
        System.out.println(ChronoUnit.DAYS.between(join, today) + "일");
        System.out.println(today.with(TemporalAdjusters.lastDayOfMonth()));
        System.out.println(today.with(TemporalAdjusters.next(DayOfWeek.MONDAY)));
    }
}
