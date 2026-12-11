package com.example.javamid.ch04;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * 중급 4편 "형식 지정과 파싱", "없는 날짜의 파싱" 절.
 *  - ofPattern: MM 은 월, mm 은 분, HH 는 0~23시다. 대소문자를 잘못 쓰면 오류 없이 다른 값이 출력된다.
 *  - ofLocalizedDate 에 Locale.KOREA 를 지정하면 패턴 없이 한국어 형식으로 출력된다.
 *  - LocalDate.parse(문자열) 은 ISO_LOCAL_DATE 를 써서 2월 30일에서 예외가 발생한다.
 *  - ofPattern 으로 만든 포매터는 ResolverStyle 기본값이 SMART 라서 2월 30일을 2월 28일로 바꾼다.
 *    입력 값을 검사하려면 ResolverStyle.STRICT 를 지정하고, 연도 패턴은 yyyy 대신 uuuu 를 쓴다.
 */
public class Format {
    public static void main(String[] args) {
        LocalDateTime dt = LocalDateTime.of(2026, 12, 25, 15, 30);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        System.out.println(dt.format(f));
        System.out.println(LocalDateTime.parse("2026-12-25 15:30", f));
        System.out.println(dt.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.KOREA)));

        // 없는 날짜의 파싱
        try {
            LocalDate.parse("2026-02-30");
        } catch (DateTimeParseException e) {
            System.out.println(e.getMessage());
        }
        DateTimeFormatter loose = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        System.out.println(LocalDate.parse("2026-02-30", loose));
        try {
            LocalDate.parse("2026-02-30", DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException e) {
            System.out.println(e.getMessage());
        }
    }
}
