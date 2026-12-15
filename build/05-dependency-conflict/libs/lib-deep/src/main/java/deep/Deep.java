package deep;

import util.Util;

public class Deep { // lib-deep: util:2.0 에 의존하는 실습 라이브러리
    public static String greet(String name) { // 인사 문자열을 돌려준다
        return Util.hello(name); // util 2.0 에만 있는 메서드다. 1.0 이 선택되면 NoSuchMethodError
    }
}
// 7번째 줄의 Util.hello 호출이 실패하면 오류 출력에 Deep.java:7 이 찍힌다.
