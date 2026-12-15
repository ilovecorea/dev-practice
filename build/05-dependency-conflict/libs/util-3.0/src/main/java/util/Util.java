package util;

/**
 * 실습 라이브러리 util 의 3.0 버전이다.
 * 2.0 에 있던 version() 을 지웠다. 버전이 높아도 이전 버전과 호환되지 않는 경우를 만든다.
 * 클래스패스에 3.0 이 들어가면 version() 을 호출하는 lib-near 에서 NoSuchMethodError 가 발생한다.
 */
public class Util {

    /** 2.0 과 같은 메서드다. lib-new 가 호출한다. */
    public static String hello(String name) {
        return "Hello, " + name;
    }
}
