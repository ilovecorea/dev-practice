package com.example.shop.core;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

/**
 * 기본 빌드에서 제외하는 테스트. 실행되면 실패하므로, 테스트 제외 설정(Surefire excludes,
 * Gradle test.exclude)이 빠지면 빌드가 바로 실패한다.
 */
class PriceSlowTest {
    @Test
    void slow() {
        fail("이 테스트는 기본 빌드에서 실행하지 않습니다");
    }
}
