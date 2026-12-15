package util;

/**
 * 실습 라이브러리 util 의 2.0 버전이다.
 * 1.0 의 version() 을 그대로 두고 hello(String) 을 추가했다.
 * 클래스패스에 1.0 이 들어가면 hello(String) 을 호출하는 lib-deep 에서 NoSuchMethodError 가 발생한다.
 */
public class Util {

    /** 이 라이브러리의 버전을 돌려준다. */
    public static String version() {
        return "2.0";
    }

    /** 2.0 에서 추가한 메서드다. lib-deep 이 호출한다. */
    public static String hello(String name) {
        return "Hello, " + name;
    }
}
