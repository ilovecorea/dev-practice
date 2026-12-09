package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TimeDepositTest {

    // 실습 달력에는 공휴일 두 개만 등록한다.
    private final TimeDeposit deposit = new TimeDeposit(
            new BusinessCalendar(Set.of(LocalDate.of(2026, 12, 25), LocalDate.of(2027, 1, 1))));

    @ParameterizedTest(name = "{0}원이면 {1}", quoteTextArguments = false)
    @CsvSource({
            "        -1, false",
            "         0, false",
            "   999999, false",
            " 1000000, true",
            " 1500000, false",
            "50000000, true",
            "50000001, false",
            "51000000, false"
    })
    void 가입_금액(long amount, boolean expected) {
        assertThat(deposit.isValidAmount(amount)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} 가입, {1}개월이면 만기일 {2}", quoteTextArguments = false)
    @CsvSource({
            "2026-01-15,  1, 2026-02-15",
            "2026-10-31,  1, 2026-11-30",
            "2027-01-31,  1, 2027-02-28",
            "2027-01-31, 13, 2028-02-29"
    })
    void 만기일(LocalDate open, int months, LocalDate expected) {
        assertThat(deposit.maturityDate(open, months)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} 가입, {1}개월이면 지급일 {2}", quoteTextArguments = false)
    @CsvSource({
            "2026-10-30, 1, 2026-11-30",
            "2026-11-25, 1, 2026-12-28",
            "2026-12-01, 1, 2027-01-04"
    })
    void 지급일(LocalDate open, int months, LocalDate expected) {
        assertThat(deposit.payDate(open, months)).isEqualTo(expected);
    }
}
