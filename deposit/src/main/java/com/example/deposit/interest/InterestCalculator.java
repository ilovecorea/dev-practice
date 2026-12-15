package com.example.deposit.interest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** 원금, 연이율(%), 일수로 이자를 계산한다. 1년은 365일, 원 미만은 버린다. */
public final class InterestCalculator {

    static final BigDecimal DAYS_IN_YEAR = BigDecimal.valueOf(365);
    static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    /** 원 미만 버리기 전에 남겨 둘 소수 자릿수 */
    static final int WORK_SCALE = 10;

    private InterestCalculator() {
    }

    /** 시작일부터 종료일 전날까지의 일수. 시작일은 넣고 종료일은 뺀다. */
    public static long days(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("종료일이 시작일보다 앞입니다: " + from + " ~ " + to);
        }
        return ChronoUnit.DAYS.between(from, to);
    }

    /** 원 미만을 버리기 전의 이자. 곱셈을 모두 마친 뒤 한 번만 나눈다. */
    public static BigDecimal exact(long principal, BigDecimal ratePercent, long days) {
        return BigDecimal.valueOf(principal)
                .multiply(ratePercent)
                .multiply(BigDecimal.valueOf(days))
                .divide(HUNDRED.multiply(DAYS_IN_YEAR), WORK_SCALE, RoundingMode.DOWN);
    }

    /** 원 단위 이자. 원 미만은 버린다. */
    public static long interest(long principal, BigDecimal ratePercent, long days) {
        return toWon(exact(principal, ratePercent, days));
    }

    /** 이율이 바뀐 구간마다 이자를 계산해 더한 뒤, 마지막에 한 번만 원 미만을 버린다. */
    public static long interest(long principal, List<RateSegment> segments) {
        BigDecimal sum = BigDecimal.ZERO;
        for (RateSegment s : segments) {
            sum = sum.add(exact(principal, s.ratePercent(), s.days()));
        }
        return toWon(sum);
    }

    public static long toWon(BigDecimal amount) {
        return amount.setScale(0, RoundingMode.DOWN).longValueExact();
    }
}
