package com.example.deposit.common;

import java.time.LocalDate;

/** CM-05 영업일. 거래일자와 다음 영업일을 계산한다. 토요일, 일요일, 휴일 목록의 날짜는 영업일이 아니다. */
public interface BusinessDayCalendar {

    /** 오늘이 속한 거래일자. 영업일이 아니면 다음 영업일을 돌려준다. */
    LocalDate today();

    boolean isBusinessDay(LocalDate date);

    /** date 다음 날부터 찾은 첫 영업일. */
    LocalDate nextBusinessDay(LocalDate date);
}
