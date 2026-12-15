package demo;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 라이브러리 lib 의 공개 클래스다.
 * SLF4J는 공개 메서드의 반환 타입에 드러나므로 api 로, commons-lang3는 메서드 본문에서만 쓰므로
 * implementation 으로 선언했다.
 */
public class Greeter {

    /** SLF4J의 Logger 를 반환한다. 반환 타입 Logger 가 이 라이브러리의 공개 API에 드러난다. */
    public static Logger logger() {
        return LoggerFactory.getLogger(Greeter.class);
    }

    /** 이름이 비어 있으면 "World" 를 넣어 인사말을 만든다. commons-lang3는 본문에서만 쓴다. */
    public static String greet(String name) {
        return "Hello, " + StringUtils.defaultIfBlank(name, "World");
    }
}
