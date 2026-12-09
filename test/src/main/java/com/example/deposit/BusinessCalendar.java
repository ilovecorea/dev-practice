package com.example.deposit;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

/** 영업일 달력. 토요일, 일요일, 등록한 공휴일은 영업일이 아니다. */
public class BusinessCalendar {

    private final Set<LocalDate> holidays;

    public BusinessCalendar(Set<LocalDate> holidays) {
        this.holidays = Set.copyOf(holidays);
    }

    public boolean isBusinessDay(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY && !holidays.contains(date);
    }

    /** 영업일이면 그날을, 아니면 다음 영업일을 돌려준다. */
    public LocalDate nextBusinessDay(LocalDate date) {
        LocalDate d = date;
        while (!isBusinessDay(d)) {
            d = d.plusDays(1);
        }
        return d;
    }
}
