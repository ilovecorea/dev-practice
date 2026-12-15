package mid;

import deep.Deep;

public class Mid { // lib-mid: lib-deep 에 의존하므로 util:2.0 이 깊이 3에 들어온다
    public static String greet() { // lib-deep 의 메서드를 그대로 호출한다
        return Deep.greet("deep"); // 결과는 "Hello, deep" 이다
    }
}
// 오류가 나면 이 7번째 줄이 Mid.java:7 로 찍힌다.
