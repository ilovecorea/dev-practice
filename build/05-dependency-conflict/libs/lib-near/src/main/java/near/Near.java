package near;

import util.Util;

public class Near { // lib-near: util:1.0 에 의존하는 실습 라이브러리
    public static String info() { // 클래스패스에 들어간 util 의 버전을 문자열로 돌려준다
        return "near uses util " + Util.version(); // util 1.0, 2.0 에 있고 3.0 에는 없는 메서드다
    }
}
// 7번째 줄의 Util.version() 호출이 실패하면 오류 출력에 Near.java:7 이 찍힌다.
