package com.example.deposit;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

/** 영업일 달력. 토요일, 일요일, 등록한 공휴일은 영업일이 아니다. */
public class BusinessCalendar {

    /** 공휴일 목록. 주말은 요일로 판단하므로 여기에 넣지 않는다. */
    private final Set<LocalDate> holidays;

    public BusinessCalendar(Set<LocalDate> holidays) {
        // 달력을 만든 뒤에 바깥에서 목록을 바꿔도 영향이 없게 복사해 둔다.
        this.holidays = Set.copyOf(holidays);
    }

    /** 토요일, 일요일, 공휴일이 아니면 영업일이다. */
    public boolean isBusinessDay(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY && !holidays.contains(date);
    }

    /** 영업일이면 그날을, 아니면 다음 영업일을 돌려준다. */
    public LocalDate nextBusinessDay(LocalDate date) {
        LocalDate d = date;
        // 공휴일 다음 날이 주말일 수 있으므로, 영업일이 나올 때까지 하루씩 넘긴다.
        while (!isBusinessDay(d)) {
            d = d.plusDays(1);
        }
        return d;
    }
}
