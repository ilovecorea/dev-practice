package com.example.javamid.ch06;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 중급 6편 "테스트 묶기와 조건부 실행" 절.
 *  - @Nested: 테스트를 상황별로 묶는다. 중첩 클래스는 static 이 아닌 내부 클래스여야 한다.
 *  - @Tag("slow"): 태그를 붙여 두면 실행할 때 고르거나 뺄 수 있다.
 *  - @Disabled: 실행하지 않는다. 그래서 테스트 결과에 건너뛴 테스트가 1건 나온다.
 *  - @EnabledForJreRange(min = JRE.JAVA_21): Java 21 이상에서만 실행한다.
 * largePrice 는 Discount 를 고치기 전에는 실패하던 테스트다("테스트로 찾은 오버플로" 절).
 */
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
