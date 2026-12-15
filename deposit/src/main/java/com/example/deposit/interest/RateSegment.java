package com.example.deposit.interest;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 같은 이율을 적용하는 기간. from은 넣고 to는 뺀다. */
public record RateSegment(LocalDate from, LocalDate to, BigDecimal ratePercent) {
    public long days() {
        return InterestCalculator.days(from, to);
    }
}
