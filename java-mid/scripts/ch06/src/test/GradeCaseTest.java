import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

// 중급 6편 "Java 17의 record와 텍스트 블록" 절. 설명은 src/test/java 의 같은 이름 파일에 있다.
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
