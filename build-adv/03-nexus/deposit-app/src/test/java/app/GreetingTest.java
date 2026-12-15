// src/test/java/app/GreetingTest.java
package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Greeting 의 결과를 확인하는 테스트. 빌드의 테스트 단계가 실행되는지 보는 용도다. */
class GreetingTest {
    @Test
    void capitalize() {
        assertEquals("Hello Parent", Greeting.of("hello parent"));
    }
}
