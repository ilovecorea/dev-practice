// src/test/java/app/GreetingTest.java
package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Greeting 의 결과를 확인하는 테스트.
 * JUnit 의존성과 버전은 업무 프로젝트에 적지 않고, Maven 에서는 부모 POM 이,
 * Gradle 에서는 convention plugin 이 정한다.
 */
class GreetingTest {
    @Test
    void capitalize() {
        assertEquals("Hello Parent", Greeting.of("hello parent"));
    }
}
