package com.example.loanapp;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 상환 스케줄 계산기. 실습 규칙은 아래와 같다.
 * - 매월 대출일과 같은 날에 갚는다. 그날이 없는 달은 그달 말일에 갚는다.
 * - 회차 이자 = 직전 회차 뒤 원금 잔액 x 연이율 / 12, 원 미만 절사.
 * - 마지막 회차에 남은 원금을 모두 갚는다.
 */
public final class ScheduleCalculator {

    private static final BigDecimal TWELVE = BigDecimal.valueOf(12);

    private ScheduleCalculator() {
    }

    public static List<Installment> calculate(RepayMethod method, long amount, BigDecimal annualRate,
                                              int months, LocalDate loanDate) {
        if (amount <= 0 || months <= 0 || annualRate.signum() < 0) {
            throw new IllegalArgumentException("대출 금액, 기간, 이율을 확인하세요");
        }
        long fixedPayment = method == RepayMethod.EQUAL_PAYMENT ? equalPayment(amount, annualRate, months) : 0;
        List<Installment> list = new ArrayList<>();
        long balance = amount;
        for (int seq = 1; seq <= months; seq++) {
            long interest = monthlyInterest(balance, annualRate);
            long principal = switch (method) {
                case BULLET -> seq == months ? balance : 0;
                case EQUAL_PRINCIPAL -> seq == months ? balance : amount / months;
                case EQUAL_PAYMENT -> seq == months ? balance : fixedPayment - interest;
            };
            balance -= principal;
            list.add(new Installment(seq, loanDate.plusMonths(seq), principal, interest, balance));
        }
        return list;
    }

    /** 원 미만을 절사한 한 달 이자. */
    static long monthlyInterest(long balance, BigDecimal annualRate) {
        return BigDecimal.valueOf(balance).multiply(annualRate)
                .divide(TWELVE, 0, RoundingMode.DOWN).longValueExact();
    }

    /** 원리금균등 월 상환액 = P x r x (1+r)^n / ((1+r)^n - 1), r = 연이율 / 12. 원 미만 절사. */
    static long equalPayment(long amount, BigDecimal annualRate, int months) {
        if (annualRate.signum() == 0) {
            return amount / months;
        }
        MathContext mc = MathContext.DECIMAL128;
        BigDecimal r = annualRate.divide(TWELVE, mc);
        BigDecimal pow = BigDecimal.ONE.add(r).pow(months, mc);
        return BigDecimal.valueOf(amount).multiply(r, mc).multiply(pow, mc)
                .divide(pow.subtract(BigDecimal.ONE), 0, RoundingMode.DOWN).longValueExact();
    }
}
