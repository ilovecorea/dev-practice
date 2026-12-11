import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 중급 6편 "단언 메서드" 절. 일부러 기댓값을 틀리게 적어 실패 메시지를 본다.
// 이 테스트는 실패하는 것이 정상이라 Gradle/Maven 빌드에는 넣지 않았다.
//  - wrongExpected: expected 는 assertEquals 의 첫 번째 인자, but was 는 두 번째 인자다.
//  - allFailures: assertAll 은 두 단언을 모두 실행하고 실패 두 건을 함께 보고한다.
class FailDemoTest {
    @Test
    void wrongExpected() {
        assertEquals(9000, Discount.apply(10000, "VIP"));
    }

    @Test
    void allFailures() {
        assertAll(
            () -> assertEquals(9000, Discount.apply(10000, "VIP")),
            () -> assertEquals(8000, Discount.apply(10000, "GOLD")));
    }
}
