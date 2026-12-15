package com.example.loanapp;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** 영업일 계산. 실습에서는 토요일과 일요일만 휴일로 본다. */
final class BusinessDays {

    private BusinessDays() {
    }

    static LocalDate plus(LocalDate date, int days) {
        LocalDate d = date;
        int count = 0;
        while (count < days) {
            d = d.plusDays(1);
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) {
                count++;
            }
        }
        return d;
    }
}
