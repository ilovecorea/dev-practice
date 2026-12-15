package com.example.fw;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/** 날짜 공통 함수. 날짜는 yyyyMMdd 문자열로 주고받는다. */
public class DateUtil {

    // SimpleDateFormat 은 여러 스레드가 함께 쓰면 결과가 틀리므로, 호출할 때마다 만든다
    private static SimpleDateFormat ymd() {
        return new SimpleDateFormat("yyyyMMdd");
    }

    public static String today() {
        return ymd().format(new Date());
    }

    public static String nowTime() {
        return new SimpleDateFormat("HHmmss").format(new Date());
    }

    /** from 부터 to 전날까지의 일수 */
    public static int daysBetween(String from, String to) {
        try {
            SimpleDateFormat ymd = ymd();
            long diff = ymd.parse(to).getTime() - ymd.parse(from).getTime();
            return (int) (diff / (24 * 60 * 60 * 1000));
        } catch (ParseException e) {
            throw new BizException("E0002", "날짜 형식 오류: " + from + ", " + to);
        }
    }
}
