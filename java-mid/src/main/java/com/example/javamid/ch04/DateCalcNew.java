package com.example.javamid.ch04;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.stream.Collectors;

/**
 * 중급 4편 "Java 8 이후 추가된 날짜 계산 메서드" 절.
 *  - datesUntil (Java 9): 날짜 범위를 스트림으로 만든다. 끝 날짜는 들어가지 않는다.
 *  - toHoursPart, toMinutesPart, toSecondsPart (Java 9): Duration 을 시, 분, 초로 나눠 읽는다.
 *  - LocalDate.ofInstant (Java 9): Instant 를 시간대의 날짜로 바꾼다.
 *  - Instant.until(Instant) (Java 23): Duration.between(start, end) 와 같은 값을 반환한다.
 * 버전별 결과는 versions/ch04/DatesUntil, versions/ch04/InstantUntil 에 있다.
 */
public class DateCalcNew {
    public static void main(String[] args) {
        LocalDate from = LocalDate.of(2026, 12, 28);
        System.out.println(from.datesUntil(LocalDate.of(2027, 1, 2)).collect(Collectors.toList()));
        System.out.println(from.datesUntil(LocalDate.of(2027, 3, 1), Period.ofMonths(1)).collect(Collectors.toList()));
        Duration d = Duration.ofSeconds(3725);
        System.out.println(d + " = " + d.toHoursPart() + "시간 " + d.toMinutesPart() + "분 " + d.toSecondsPart() + "초");
        System.out.println(LocalDate.ofInstant(Instant.parse("2026-12-24T16:00:00Z"), ZoneId.of("Asia/Seoul")));

        // Java 25
        Instant start = Instant.parse("2026-12-25T00:00:00Z");
        Instant end = Instant.parse("2026-12-25T01:30:00Z");
        System.out.println(start.until(end));
        System.out.println(Duration.between(start, end));
    }
}
