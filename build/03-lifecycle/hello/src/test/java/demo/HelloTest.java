package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * greet 의 반환값을 확인하는 테스트다.
 * Maven에서는 test 단계(maven-surefire-plugin), Gradle에서는 test 태스크가 이 테스트를 실행한다.
 */
class HelloTest {
    @Test
    void greet() {
        // greet 가 "Hello, " 뒤에 이름을 붙여 돌려주는지 확인한다.
        assertEquals("Hello, Kim", Hello.greet("Kim"));
    }
}
