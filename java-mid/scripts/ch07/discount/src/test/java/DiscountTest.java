import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// 중급 7편의 빌드 실습에 쓰는 테스트. 글의 빌드 로그에 나오는 "Tests run: 2" 에 맞춰 테스트 두 개를 둔다.
@DisplayName("할인 계산")
class DiscountTest {
    @Test
    @DisplayName("VIP는 20% 할인한다")
    void vip() {
        assertEquals(8000, Discount.apply(10000, "VIP"));
    }

    @Test
    void negativePrice() {
        assertThrows(IllegalArgumentException.class, () -> Discount.apply(-1, "VIP"));
    }
}
