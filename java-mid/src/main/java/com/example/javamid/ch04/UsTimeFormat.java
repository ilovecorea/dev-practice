package com.example.javamid.ch04;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.Locale;

/**
 * 중급 4편 "미국 시간 형식의 공백 변경" 절.
 * Java 20에서 locale 데이터가 CLDR 42로 올라가면서, 미국 locale 의 시간 형식에서 PM 앞 공백이
 * 일반 공백(U+0020)에서 좁은 줄바꿈 금지 공백(NNBSP, U+202F)으로 바뀌었다. LTS 버전 기준으로 Java 21부터다.
 *  - 첫 줄: 화면에서는 "3:30 PM" 으로 보이지만 PM 앞 문자가 U+202F 다.
 *  - 둘째 줄: 일반 공백이 든 "3:30 PM" 은 locale 형식으로 파싱되지 않는다.
 *  - 셋째 줄: ofPattern("h:mm a") 처럼 패턴에 적은 공백은 일반 공백 그대로라서 모든 버전에서 같다.
 * 글에서 미국 시간 형식 변수의 이름은 us 다. 여기서는 두 코드 조각을 한 메서드에 넣느라 둘째 변수를 usTime 으로 적었다.
 * Java 8, 11, 17의 결과는 versions/ch04/UsTime 에 있다.
 */
public class UsTimeFormat {
    public static void main(String[] args) {
        LocalDateTime dt = LocalDateTime.of(2026, 12, 25, 15, 30);
        String us = dt.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.US));
        System.out.println(us + " | " + String.format("U+%04X", (int) us.charAt(us.length() - 3)));

        DateTimeFormatter usTime = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.US);
        try {
            System.out.println(LocalTime.parse("3:30 PM", usTime));
        } catch (DateTimeParseException e) {
            System.out.println(e.getMessage());
        }
        DateTimeFormatter fixed = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
        System.out.println(LocalTime.of(15, 30).format(fixed) + " | " + LocalTime.parse("3:30 PM", fixed));
    }
}
