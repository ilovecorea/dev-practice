package com.example.core.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** 영업일 달력과 계정계 영업일, 채널별 거래 시간을 조회한다. */
@Component
public class BusinessDay {

    public static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final JdbcClient jdbc;

    public BusinessDay(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** 계정계 영업일. 시스템 날짜가 아니라 일자 전환으로 바뀌는 값이다. */
    public String bizDate() {
        return jdbc.sql("SELECT ctl_value FROM sys_control WHERE ctl_key = 'BIZ_DATE'")
                .query(String.class).single();
    }

    public boolean isHoliday(LocalDate date) {
        return jdbc.sql("SELECT holiday_yn FROM biz_calendar WHERE cal_date = ?")
                .param(date)
                .query(String.class).optional()
                .map("Y"::equals)
                .orElseThrow(() -> new IllegalStateException("영업일 달력에 없는 날짜입니다: " + date));
    }

    /** 주어진 날짜 다음의 첫 영업일. */
    public LocalDate nextBizDate(LocalDate date) {
        return jdbc.sql("SELECT MIN(cal_date) FROM biz_calendar WHERE cal_date > ? AND holiday_yn = 'N'")
                .param(date)
                .query(LocalDate.class).optional()
                .orElseThrow(() -> new IllegalStateException("영업일 달력에 다음 영업일이 없습니다: " + date));
    }

    /** 채널의 거래 시간 규칙을 검사한다. 거래할 수 없으면 오류 코드를, 거래할 수 있으면 빈 값을 돌려준다. */
    public Optional<BizException> checkTime(String channel, LocalDateTime now) {
        record Rule(String openHm, String closeHm, String holidayOpen) {
        }
        Rule rule = jdbc.sql("SELECT open_hm, close_hm, holiday_open FROM channel_time_rule WHERE channel = ?")
                .param(channel)
                .query(Rule.class).optional()
                .orElse(null);
        if (rule == null) {
            return Optional.empty();
        }
        if (rule.holidayOpen().equals("N") && isHoliday(now.toLocalDate())) {
            return Optional.of(new BizException(ErrorCode.C005, now.toLocalDate()));
        }
        String hm = now.format(DateTimeFormatter.ofPattern("HHmm"));
        if (hm.compareTo(rule.openHm()) < 0 || hm.compareTo(rule.closeHm()) >= 0) {
            return Optional.of(new BizException(ErrorCode.C006, hhmm(rule.openHm()), hhmm(rule.closeHm())));
        }
        return Optional.empty();
    }

    private static String hhmm(String hm) {
        return hm.substring(0, 2) + ":" + hm.substring(2);
    }
}
