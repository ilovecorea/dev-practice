package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.deposit.common.BusinessDayCalendar;
import com.example.deposit.common.InMemoryBusinessDayCalendar;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** CM-05 영업일: 공통 모듈 설계서 3절의 영업일 규칙을 확인한다. */
class BusinessDayCalendarTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final Set<LocalDate> HOLIDAYS = Set.of(LocalDate.of(2026, 12, 25), LocalDate.of(2027, 1, 1));

    private BusinessDayCalendar calendarAt(String dateTime) {
        Clock clock = Clock.fixed(Instant.parse(dateTime), SEOUL);
        return new InMemoryBusinessDayCalendar(clock, HOLIDAYS);
    }

    @Test
    void weekdayIsBusinessDay() {
        // 2026-12-24 목요일 10시(한국 시간)
        assertThat(calendarAt("2026-12-24T01:00:00Z").today()).isEqualTo(LocalDate.of(2026, 12, 24));
    }

    @Test
    void holidayMovesToNextBusinessDay() {
        // 2026-12-25 금요일은 휴일이고, 26일과 27일은 주말이다.
        assertThat(calendarAt("2026-12-25T01:00:00Z").today()).isEqualTo(LocalDate.of(2026, 12, 28));
    }

    @Test
    void nextBusinessDaySkipsHolidayAndWeekend() {
        BusinessDayCalendar calendar = calendarAt("2026-12-24T01:00:00Z");
        assertThat(calendar.nextBusinessDay(LocalDate.of(2026, 12, 31))).isEqualTo(LocalDate.of(2027, 1, 4));
    }
}
