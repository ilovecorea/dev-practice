import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;

import static org.junit.jupiter.api.Assertions.assertEquals;

// 중급 6편 "테스트 묶기와 조건부 실행" 절. 설명은 src/test/java 의 같은 이름 파일에 있다.
class MemberNestedTest {
    @Nested
    @DisplayName("VIP 회원")
    class Vip {
        @Test
        void discount() {
            assertEquals(8000, Discount.apply(10000, "VIP"));
        }

        @Test
        @Tag("slow")
        void largePrice() {
            assertEquals(80_000_000, Discount.apply(100_000_000, "VIP"));
        }
    }

    @Nested
    @DisplayName("일반 회원")
    class Basic {
        @Test
        void noDiscount() {
            assertEquals(10000, Discount.apply(10000, "BASIC"));
        }

        @Test
        @Disabled("등급 정책 확정 전")
        void silverGrade() {
            assertEquals(9500, Discount.apply(10000, "SILVER"));
        }

        @Test
        @EnabledForJreRange(min = JRE.JAVA_21)
        void onlyOnJava21AndLater() {
            assertEquals(10000, Discount.apply(10000, "BASIC"));
        }
    }
}
