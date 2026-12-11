import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 중급 6편 "테스트 작성과 실행", "테스트 인스턴스의 생명주기" 절. 설명은 src/test/java 의 같은 이름 파일에 있다.
@DisplayName("할인 계산")
class DiscountTest {
    private int count;

    @BeforeEach
    void setUp() {
        count++;
        System.out.println("setUp: count=" + count + ", instance=" + System.identityHashCode(this));
    }

    @Test
    @DisplayName("VIP는 20% 할인한다")
    void vip() {
        assertEquals(8000, Discount.apply(10000, "VIP"));
    }

    @Test
    void otherGrades() {
        assertAll(
            () -> assertEquals(9000, Discount.apply(10000, "GOLD")),
            () -> assertEquals(10000, Discount.apply(10000, "BASIC")));
    }

    @Test
    void negativePrice() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> Discount.apply(-1, "VIP"));
        assertEquals("price must not be negative: -1", e.getMessage());
    }
}
