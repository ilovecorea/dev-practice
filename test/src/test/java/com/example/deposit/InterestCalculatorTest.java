package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 이자 계산의 대표 사례를 시험하는 단위 테스트. DB 없이 실행된다. */
class InterestCalculatorTest {

    private final InterestCalculator calc = new InterestCalculator();

    @Test
    void 일년_만기_이자() {
        // 10,000,000 x 0.035 x 365 / 365 = 350,000
        long interest = calc.interest(10_000_000, new BigDecimal("0.035"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1));
        assertThat(interest).isEqualTo(350_000);
    }

    @Test
    void 원_미만은_버린다() {
        // 1,000,000 x 0.035 x 10 / 365 = 958.90...
        long interest = calc.interest(1_000_000, new BigDecimal("0.035"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 11));
        assertThat(interest).isEqualTo(958);
    }

    @Test
    void 종료일이_시작일보다_앞서면_예외() {
        assertThatThrownBy(() -> calc.interest(1_000_000, new BigDecimal("0.035"),
                LocalDate.of(2026, 1, 11), LocalDate.of(2026, 1, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
