package com.example.deposit.settle;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;

/** 보통예금의 결산 기준일과 원가일. 공휴일은 11편에서 영업일 달력으로 바꾼다. */
public final class SettleCalendar {

    private SettleCalendar() {
    }

    /** 결산 기준일: 6월과 12월의 셋째 일요일 */
    public static LocalDate baseDate(int year, Month month) {
        if (month != Month.JUNE && month != Month.DECEMBER) {
            throw new IllegalArgumentException("보통예금의 결산 월은 6월과 12월입니다: " + month);
        }
        return LocalDate.of(year, month, 1).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.SUNDAY));
    }

    /** 원가일: 기준일에 이은 첫 영업일. 실습에서는 토요일과 일요일만 영업일에서 뺀다. */
    public static LocalDate payDate(LocalDate baseDate) {
        LocalDate d = baseDate.plusDays(1);
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.plusDays(1);
        }
        return d;
    }
}
