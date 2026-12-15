package com.example.deposit.tax;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 이자에서 원천징수하는 세금을 계산한다.
 * 이자소득세는 이자 x 14%(소득세법 제129조 제1항 제1호 라목),
 * 개인지방소득세는 이자소득세 x 10%(지방세법 제103조의13 제1항)이고,
 * 둘 다 10원 미만을 버린다(국고금 관리법 제47조 제1항을 실습 규칙으로 적용).
 */
public final class WithholdingTax {

    public static final BigDecimal INCOME_TAX_RATE = new BigDecimal("14");
    private static final BigDecimal LOCAL_TAX_RATE = new BigDecimal("10");
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TEN = BigDecimal.TEN;

    private WithholdingTax() {
    }

    /** 세금 계산 결과. netInterest 는 고객이 받는 이자다. */
    public record Result(long interest, long incomeTax, long localTax) {
        public long total() {
            return incomeTax + localTax;
        }

        public long netInterest() {
            return interest - total();
        }
    }

    public static Result compute(long interest) {
        if (interest < 0) {
            throw new IllegalArgumentException("이자가 음수입니다: " + interest);
        }
        long incomeTax = truncateTen(BigDecimal.valueOf(interest).multiply(INCOME_TAX_RATE).divide(HUNDRED));
        long localTax = truncateTen(BigDecimal.valueOf(incomeTax).multiply(LOCAL_TAX_RATE).divide(HUNDRED));
        return new Result(interest, incomeTax, localTax);
    }

    /** 10원 미만을 버린다. 전액이 10원 미만이면 0원이다. */
    static long truncateTen(BigDecimal amount) {
        return amount.divide(TEN, 0, RoundingMode.DOWN).multiply(TEN).longValueExact();
    }
}
