package com.example.javamid.ch06;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 중급 6편 "테스트 작성과 실행", "테스트 인스턴스의 생명주기" 절.
 * @BeforeEach 를 붙인 setUp 은 테스트 메서드마다 먼저 실행된다.
 * JUnit 은 테스트 메서드마다 테스트 클래스의 객체를 새로 만든다. 그래서 count 는 늘 1이고 instance 값은 매번 다르다.
 *  - assertEquals(기댓값, 실제 값): 기댓값을 첫 번째 인자로 적는다.
 *  - assertAll: 안에 넣은 단언을 모두 실행하고 실패한 단언을 한꺼번에 보고한다.
 *  - assertThrows: 예외가 발생하는지 확인하고, 발생한 예외를 반환한다.
 */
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
