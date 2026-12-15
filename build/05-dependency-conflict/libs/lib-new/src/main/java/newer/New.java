package newer;

import util.Util;

/**
 * lib-new: util:3.0 에 의존하는 실습 라이브러리다.
 * util 3.0 에도 있는 hello(String) 만 호출하므로, Gradle 이 util 3.0 을 골라도 이 메서드는 정상 실행된다.
 * (new 는 Java 예약어라 패키지 이름을 newer 로 지었다.)
 */
public class New {

    /** "Hello, new" 를 돌려준다. */
    public static String greet() {
        return Util.hello("new");
    }
}
