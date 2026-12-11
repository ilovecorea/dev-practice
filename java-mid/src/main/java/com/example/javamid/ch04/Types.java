package com.example.javamid.ch04;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * 중급 4편 "날짜와 시간 타입", "불변 객체와 반환값" 절.
 *  - LocalDate, LocalTime, LocalDateTime: 시간대가 없는 날짜와 시간
 *  - ZonedDateTime: 시간대가 있는 날짜와 시간. OffsetDateTime 은 UTC와의 차이만 가진다.
 *  - Instant: UTC 기준의 한 시각. 마지막 출력 줄의 Z 가 UTC 를 뜻한다.
 * java.time 의 메서드는 원래 객체를 바꾸지 않고 새 객체를 반환한다. plusDays 뒤에도 date 는 그대로다.
 */
public class Types {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 12, 25);
        LocalTime time = LocalTime.of(15, 30);
        LocalDateTime dt = LocalDateTime.of(date, time);
        ZonedDateTime seoul = dt.atZone(ZoneId.of("Asia/Seoul"));
        OffsetDateTime offset = seoul.toOffsetDateTime();
        Instant instant = seoul.toInstant();
        System.out.println(date + " | " + time + " | " + dt);
        System.out.println(seoul);
        System.out.println(offset);
        System.out.println(instant);

        // 불변 객체와 반환값
        LocalDate next = date.plusDays(1);
        System.out.println(date + " -> " + next);
        System.out.println(date.getMonth() + " " + date.getMonthValue() + " " + date.getDayOfWeek());
    }
}
