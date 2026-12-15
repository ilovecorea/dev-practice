package com.example.deposit.common;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

/** 영업일 계산의 실습용 구현. 운영에서는 휴일 목록을 DB의 영업일 테이블에서 읽는다. */
public class InMemoryBusinessDayCalendar implements BusinessDayCalendar {

    private final Clock clock;
    private final Set<LocalDate> holidays;

    public InMemoryBusinessDayCalendar(Clock clock, Set<LocalDate> holidays) {
        this.clock = clock;
        this.holidays = Set.copyOf(holidays);
    }

    @Override
    public LocalDate today() {
        LocalDate date = LocalDate.now(clock);
        return isBusinessDay(date) ? date : nextBusinessDay(date);
    }

    @Override
    public boolean isBusinessDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !holidays.contains(date);
    }

    @Override
    public LocalDate nextBusinessDay(LocalDate date) {
        LocalDate next = date.plusDays(1);
        while (!isBusinessDay(next)) {
            next = next.plusDays(1);
        }
        return next;
    }
}
