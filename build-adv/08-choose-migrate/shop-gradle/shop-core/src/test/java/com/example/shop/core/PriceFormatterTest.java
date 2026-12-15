package com.example.shop.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * PriceFormatter 의 테스트. 기본 빌드에서 실행되는 테스트는 이 클래스의 2건이다.
 */
class PriceFormatterTest {
    // 공백 제거, 첫 글자 대문자, 쉼표 넣기를 확인한다.
    @Test
    void label() {
        assertEquals("Coffee Beans 12,000", PriceFormatter.label("  coffee beans ", 12000));
    }

    // 리소스 필터링이 기본값(local)과 프로젝트 버전을 넣었는지 확인한다.
    // prod 값으로 빌드하면(-Pprod, -Papp.env=prod) 이 테스트는 실패한다.
    @Test
    void env() throws Exception {
        assertEquals("local/1.0.0", PriceFormatter.env());
    }
}
