package com.example.javamid.ch04;

import java.time.Duration;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * 중급 4편 "시간대", "서머타임 시작일에 하루를 더한 결과" 절.
 *  - withZoneSameInstant: 같은 시각을 다른 시간대로 보여 준다. 서울 25일 9시는 뉴욕 24일 19시다.
 *  - 뉴욕에서는 2026년 3월 8일 2시에 시계를 3시로 앞당긴다. 그날 2시 30분은 없는 시각이라 3시 30분으로 바뀐다.
 *  - Period.ofDays(1) 을 더하면 다음 날 같은 시각이 되고, Duration.ofDays(1) 을 더하면 정확히 24시간 뒤가 된다.
 *    서머타임이 시작되는 날에는 하루가 23시간이라 두 값이 한 시간 다르다.
 */
public class Zones {
    public static void main(String[] args) {
        ZonedDateTime seoul = ZonedDateTime.of(2026, 12, 25, 9, 0, 0, 0, ZoneId.of("Asia/Seoul"));
        ZonedDateTime ny = seoul.withZoneSameInstant(ZoneId.of("America/New_York"));
        System.out.println(seoul);
        System.out.println(ny);
        System.out.println(seoul.toInstant().equals(ny.toInstant()));

        // 서머타임 시작일
        ZoneId nyZone = ZoneId.of("America/New_York");
        System.out.println(ZonedDateTime.of(2026, 3, 8, 2, 30, 0, 0, nyZone));
        ZonedDateTime before = ZonedDateTime.of(2026, 3, 7, 12, 0, 0, 0, nyZone);
        System.out.println(before.plus(Period.ofDays(1)));
        System.out.println(before.plus(Duration.ofDays(1)));
        System.out.println(Duration.between(before, before.plus(Period.ofDays(1))));
    }
}
