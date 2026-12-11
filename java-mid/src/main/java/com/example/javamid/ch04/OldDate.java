package com.example.javamid.ch04;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * 중급 4편 "기존 Date와 Calendar의 문제" 절.
 *  - Calendar 는 1월을 0으로 센다. 12를 넘기면 다음 해 1월이 된다.
 *  - Date 는 값을 바꿀 수 있다. copy 는 start 와 같은 객체라서, copy 를 바꾸면 start 도 바뀐다.
 */
public class OldDate {
    public static void main(String[] args) {
        Calendar cal = new GregorianCalendar(2026, 12, 25);
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
        System.out.println(f.format(cal.getTime()));
        Calendar ok = new GregorianCalendar(2026, Calendar.DECEMBER, 25);
        System.out.println(f.format(ok.getTime()));

        Date start = ok.getTime();
        Date copy = start;
        copy.setTime(copy.getTime() + 24L * 60 * 60 * 1000);
        System.out.println(f.format(start));
    }
}
