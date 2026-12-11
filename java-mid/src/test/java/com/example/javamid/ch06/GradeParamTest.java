package com.example.javamid.ch06;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 중급 6편 "매개변수화 테스트" 절.
 * 같은 테스트를 입력값만 바꿔 여러 번 실행한다. @Test 대신 @ParameterizedTest 를 붙인다.
 *  - @ValueSource: 값 하나짜리 입력을 넘긴다.
 *  - @CsvSource: 한 줄이 테스트 한 번이고, 쉼표로 나눈 값이 매개변수에 차례로 들어간다.
 *  - name 속성의 {0}, {1}, {2} 는 첫째, 둘째, 셋째 인자다. 실행 결과에서 테스트를 입력값으로 구분할 수 있다.
 */
class GradeParamTest {
    @ParameterizedTest
    @ValueSource(ints = {0, 100, 10000})
    void basicKeepsPrice(int price) {
        assertEquals(price, Discount.apply(price, "BASIC"));
    }

    @ParameterizedTest(name = "{1} {0}원 -> {2}원")
    @CsvSource({"10000, VIP, 8000", "10000, GOLD, 9000", "10000, BASIC, 10000"})
    void byGrade(int price, String grade, int expected) {
        assertEquals(expected, Discount.apply(price, grade));
    }
}
