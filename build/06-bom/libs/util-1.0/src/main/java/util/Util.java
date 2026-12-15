package util;

/**
 * 실습 라이브러리 util 의 1.0 버전이다.
 * version() 메서드만 있다. 2.0 에서 추가되는 hello(String) 은 없다.
 */
public class Util {

    /** 이 라이브러리의 버전을 돌려준다. lib-near 가 호출한다. */
    public static String version() {
        return "1.0";
    }
}
