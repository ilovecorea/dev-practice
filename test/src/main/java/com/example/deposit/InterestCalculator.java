package com.example.deposit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 단리 이자를 계산한다. 원 미만은 버린다. */
public class InterestCalculator {

    /** 1년은 윤년에도 365일로 계산한다. */
    private static final BigDecimal DAYS_IN_YEAR = BigDecimal.valueOf(365);

    /**
     * 이자 = 원금 x 연이율 x 일수 / 365.
     *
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
        // 시작일은 넣고 종료일은 뺀 일수다. 같은 날이면 0일이다.
        long days = ChronoUnit.DAYS.between(from, to);
        // 곱셈을 모두 한 뒤 마지막에 한 번만 나눠, 중간 계산에서 소수 자리가 잘리지 않게 한다.
        // double 은 0.035 같은 값을 정확히 담지 못하므로 BigDecimal 로 계산한다.
        return BigDecimal.valueOf(principal)
                .multiply(annualRate)
                .multiply(BigDecimal.valueOf(days))
                .divide(DAYS_IN_YEAR, 0, RoundingMode.DOWN)
                .longValueExact();
    }
}
