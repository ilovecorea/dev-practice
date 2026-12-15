package com.example.fw;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/** 날짜 공통 함수. 날짜는 yyyyMMdd 문자열로 주고받는다. */
public class DateUtil {

    private static final SimpleDateFormat YMD = new SimpleDateFormat("yyyyMMdd");
    private static final SimpleDateFormat HMS = new SimpleDateFormat("HHmmss");

    public static String today() {
        return YMD.format(new Date());
    }

    public static String nowTime() {
        return HMS.format(new Date());
    }

    /** from 부터 to 전날까지의 일수 */
    public static int daysBetween(String from, String to) {
        try {
            long diff = YMD.parse(to).getTime() - YMD.parse(from).getTime();
            return (int) (diff / (24 * 60 * 60 * 1000));
        } catch (ParseException e) {
            throw new BizException("E0002", "날짜 형식 오류: " + from + ", " + to);
        }
    }
}
