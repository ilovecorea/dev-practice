package com.example.deposit.time;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** 정기예금 해지 결과. lines 는 이율별 이자 계산 내역이다. */
public record CloseResult(String closeType, List<Line> lines, long interest, long payAmount) {

    /** 같은 이율로 계산한 기간. to 는 빼고 계산한다. */
    public record Line(String rateName, LocalDate from, LocalDate to, long days, BigDecimal rate, BigDecimal exact) {
    }
}
