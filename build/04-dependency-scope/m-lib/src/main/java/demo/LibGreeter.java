package demo;

import org.apache.commons.lang3.StringUtils;

/**
 * 전이 의존성 실습용 라이브러리 m-lib 의 클래스다.
 * 메서드 본문에서 commons-lang3(compile 범위)를 쓴다.
 */
public class LibGreeter {
    /** 이름이 비어 있으면 "World" 를 넣어 인사말을 만든다. */
    public static String greet(String name) {
        return "Hello, " + StringUtils.defaultIfBlank(name, "World");
    }
}
