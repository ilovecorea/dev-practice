package com.example.javamid.ch06;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 중급 6편 "Java 17의 record와 텍스트 블록" 절.
 *  - @MethodSource: 지정한 이름의 정적 메서드(cases)가 반환하는 스트림에서 입력값을 가져온다.
 *    record 는 컴파일러가 toString 을 만들어 주므로 실행 결과에 입력값이 그대로 보인다.
 *  - @CsvSource 의 textBlock: 텍스트 블록의 한 줄이 테스트 한 번이다.
 *    useHeadersInDisplayName 을 true 로 지정하면 첫 줄을 열 이름으로 읽어 표시 이름에 넣는다.
 */
class GradeCaseTest {
    record Case(int price, String grade, int expected) {}

    static Stream<Case> cases() {
        return Stream.of(new Case(10000, "VIP", 8000), new Case(10000, "GOLD", 9000));
    }

    @ParameterizedTest
    @MethodSource("cases")
    void byRecord(Case c) {
        assertEquals(c.expected(), Discount.apply(c.price(), c.grade()));
    }

    @ParameterizedTest
    @CsvSource(useHeadersInDisplayName = true, textBlock = """
        price, grade, expected
        10000, VIP,   8000
        10000, GOLD,  9000
        """)
    void byTextBlock(int price, String grade, int expected) {
        assertEquals(expected, Discount.apply(price, grade));
    }
}
