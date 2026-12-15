package demo;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.commons.lang3.StringUtils;

/**
 * 인사말을 돌려주는 서블릿이다.
 * 서블릿 API(provided 범위)와 commons-lang3(compile 범위)를 소스 코드에서 직접 쓴다.
 * 그래서 두 의존성은 소스 컴파일 클래스패스에 있어야 한다.
 */
public class HelloServlet extends HttpServlet {

    /**
     * 요청 파라미터 name 이 비어 있으면 기본값 "World" 를 넣는다.
     * 비어 있는지 확인하는 데 commons-lang3의 StringUtils 를 쓴다.
     */
    static String nameOrDefault(String name) {
        return StringUtils.defaultIfBlank(name, "World");
    }

    /** GET 요청에 "Hello, 이름" 을 평문으로 응답한다. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().print("Hello, " + nameOrDefault(req.getParameter("name")));
    }
}
