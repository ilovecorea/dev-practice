package com.example.bank.interest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * InterestRule11 의 테스트. 테스트 메서드 4개에서 테스트 9건이 실행된다(매개변수 테스트 6건 포함).
 */
class InterestRule11Test {
    // 금액 2만 건을 넣고 건수가 맞는지 확인한다. 테스트 실행에 시간이 들게 하려고 건수를 크게 잡았다.
    @Test
    void summaryCountsAll() {
        List<Long> amounts = new ArrayList<>();
        for (long a = 0; a < 20000; a++) {
            amounts.add(a * 7);
        }
        assertEquals(20000L, InterestRule11.summary(amounts).get("count"));
    }

    // 규칙을 적용한 금액이 원래 금액보다 작아지지 않는지 확인한다.
    @ParameterizedTest
    @ValueSource(longs = {0, 1, 99, 1000, 123456, 9999999})
    void applyIsNotSmaller(long amount) {
        assertTrue(InterestRule11.apply(amount) >= amount);
    }

    // 음수 금액으로는 Line 을 만들 수 없는지 확인한다.
    @Test
    void negativeAmountFails() {
        assertThrows(IllegalArgumentException.class, () -> new InterestRule11.Line("A", -1, "x"));
    }

    // 세 글자 이상의 코드는 앞 두 글자, 금액, 메모로 형식을 만든다.
    @Test
    void formatLongCode() {
        assertEquals("AB:10:m", new InterestRule11.Line("ABC", 10, "m").format());
    }
}
