package com.example.deposit.common;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/** 거래번호 채번의 실습용 구현. 운영에서는 DB 시퀀스로 일련번호를 받는다. 서버를 다시 시작하면 일련번호가 1부터 다시 시작한다. */
public class InMemoryTransactionNoGenerator implements TransactionNoGenerator {

    private static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;

    private final BusinessDayCalendar calendar;
    private final AtomicLong sequence = new AtomicLong();

    public InMemoryTransactionNoGenerator(BusinessDayCalendar calendar) {
        this.calendar = calendar;
    }

    @Override
    public String next() {
        LocalDate date = calendar.today();
        return date.format(DATE) + String.format("%07d", sequence.incrementAndGet());
    }
}
