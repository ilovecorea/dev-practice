package com.example.deposit;

import java.time.LocalDate;

/** 실습용 정기예금 상품의 업무 규칙. */
public class TimeDeposit {

    /** 가입 금액의 하한, 상한, 단위(원). */
    static final long MIN_AMOUNT = 1_000_000L;
    static final long MAX_AMOUNT = 50_000_000L;
    static final long UNIT = 1_000_000L;

    private final BusinessCalendar calendar;

    public TimeDeposit(BusinessCalendar calendar) {
        this.calendar = calendar;
    }

    /** 가입 금액은 100만 원 이상 5,000만 원 이하이고 100만 원 단위다. */
    public boolean isValidAmount(long amount) {
        return amount >= MIN_AMOUNT && amount <= MAX_AMOUNT && amount % UNIT == 0;
    }

    /** 만기일은 가입일에서 계약 기간(개월)만큼 지난 날이다. 그 달에 같은 날짜가 없으면 그 달의 말일이다. */
    public LocalDate maturityDate(LocalDate openDate, int months) {
        // plusMonths 는 같은 날짜가 없는 달이면 그 달의 말일로 맞춘다(1월 31일 + 1개월 = 2월 28일 또는 29일).
        return openDate.plusMonths(months);
    }

    /** 만기일이 영업일이 아니면 원리금은 다음 영업일에 지급한다. */
    public LocalDate payDate(LocalDate openDate, int months) {
        return calendar.nextBusinessDay(maturityDate(openDate, months));
    }
}
