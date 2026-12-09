package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 이자 계산의 경곗값을 표로 시험한다. 한 줄이 테스트 하나다. */
class InterestBoundaryTest {

    private final InterestCalculator calculator = new InterestCalculator();

    // 열은 원금, 시작일, 종료일, 기대 이자다. 연이율은 3.5%로 고정한다.
    @ParameterizedTest(name = "{0}원, {1} ~ {2} 이면 이자 {3}원", quoteTextArguments = false)
    @CsvSource({
            // 기간의 경계: 같은 날, 하루, 1년(평년), 1년(윤년이 끼면 366일)
            "10000000, 2026-12-09, 2026-12-09,       0",
            "10000000, 2026-12-09, 2026-12-10,     958",
            "10000000, 2026-01-01, 2027-01-01, 350000",
            "10000000, 2028-01-01, 2029-01-01, 350958",
            // 원 미만 절사의 경계: 이자가 1원이 되는 원금
            "    10428, 2026-12-09, 2026-12-10,       0",
            "    10429, 2026-12-09, 2026-12-10,       1",
            // 원금의 경계
            "       0, 2026-01-01, 2027-01-01,       0"
    })
    void 이자(long principal, LocalDate from, LocalDate to, long expected) {
        assertThat(calculator.interest(principal, new BigDecimal("0.035"), from, to)).isEqualTo(expected);
    }
}
