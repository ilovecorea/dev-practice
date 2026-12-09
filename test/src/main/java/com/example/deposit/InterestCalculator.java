package com.example.deposit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 단리 이자를 계산한다. 원 미만은 버린다. */
public class InterestCalculator {

    private static final BigDecimal DAYS_IN_YEAR = BigDecimal.valueOf(365);

    /**
     * @param principal  원금(원)
     * @param annualRate 연이율(예: 0.035는 연 3.5%)
     * @param from       이자 계산 시작일(포함)
     * @param to         이자 계산 종료일(제외)
     */
    public long interest(long principal, BigDecimal annualRate, LocalDate from, LocalDate to) {
        if (principal < 0) {
            throw new IllegalArgumentException("원금은 0 이상이어야 합니다: " + principal);
        }
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("종료일이 시작일보다 앞섭니다: " + from + " ~ " + to);
        }
        long days = ChronoUnit.DAYS.between(from, to);
        return BigDecimal.valueOf(principal)
                .multiply(annualRate)
                .multiply(BigDecimal.valueOf(days))
                .divide(DAYS_IN_YEAR, 0, RoundingMode.DOWN)
                .longValueExact();
    }
}
