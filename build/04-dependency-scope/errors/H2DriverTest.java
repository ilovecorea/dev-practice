package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * 테스트 코드에서 runtime 범위(Gradle은 runtimeOnly) 의존성의 클래스를 직접 쓰는 예제다.
 * src/test/java/demo/ 에 복사해 실행한다.
 * - Maven(m-app): runtime 범위가 테스트 컴파일 클래스패스에 들어가므로 컴파일되고, 테스트 세 개가 통과한다.
 * - Gradle(g-app): runtimeOnly 는 테스트 컴파일 클래스패스에 들어가지 않으므로
 *   compileTestJava 가 "package org.h2 does not exist" 오류로 실패한다.
 */
class H2DriverTest {
    @Test
    void driverClassName() {
        assertEquals("org.h2.Driver", org.h2.Driver.class.getName());
    }
}
