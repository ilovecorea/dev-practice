package demo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import org.junit.jupiter.api.Test;

/**
 * 테스트 실행 클래스패스에 어떤 의존성이 들어가는지 확인하는 테스트 두 개다.
 */
class ClasspathTest {

    /**
     * HelloServlet 객체를 만든다.
     * 상위 클래스 HttpServlet 이 테스트 실행 클래스패스에 없으면 NoClassDefFoundError 로 실패한다.
     * Gradle에서 서블릿 API를 compileOnly 로 선언하면 이 테스트가 실패한다.
     *
     * 만든 객체를 다른 메서드에 넘기거나 HelloServlet 의 메서드를 부르지 않는다.
     * 그렇게 하면 javac가 상위 클래스를 확인해야 해서, compileOnly 일 때 테스트 컴파일 단계에서
     * "cannot access HttpServlet" 오류로 먼저 실패하기 때문이다.
     */
    @Test
    void createsServlet() {
        new HelloServlet();
    }

    /**
     * DriverManager 로 H2 메모리 데이터베이스에 접속한다.
     * 코드에는 java.sql 인터페이스만 쓰고 H2 클래스는 쓰지 않으므로,
     * H2(runtime 범위)는 테스트 실행 클래스패스에만 있으면 된다.
     */
    @Test
    void connectsToH2() throws Exception {
        try (Connection con = DriverManager.getConnection("jdbc:h2:mem:test")) {
            assertTrue(con.isValid(1));
        }
    }
}
