package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 정기예금의 가입 금액, 만기일, 지급일 규칙을 경곗값으로 시험한다. */
class TimeDepositTest {

    // 실습 달력에는 공휴일 두 개만 등록한다.
    private final TimeDeposit deposit = new TimeDeposit(
            new BusinessCalendar(Set.of(LocalDate.of(2026, 12, 25), LocalDate.of(2027, 1, 1))));

    // 하한(100만 원)과 상한(5,000만 원)의 바로 안쪽과 바깥쪽, 단위에 맞지 않는 금액을 넣는다.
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

    // 같은 날짜가 있는 달, 30일까지인 달, 평년 2월, 윤년 2월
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

    // 만기일이 영업일, 공휴일(12월 25일) 뒤에 주말이 이어지는 날, 공휴일(1월 1일) 뒤에 주말이 이어지는 날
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
