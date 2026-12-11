import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

// 중급 6편 "매개변수화 테스트" 절. 설명은 src/test/java 의 같은 이름 파일에 있다.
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
