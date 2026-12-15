package app;

import mid.Mid;
import near.Near;

/**
 * 실습 애플리케이션이다. lib-near 와 lib-mid 의 메서드를 차례로 호출한다.
 * 클래스패스에 util 1.0 이 들어가면 두 번째 호출(lib-deep 의 Util.hello)에서 NoSuchMethodError 가 발생하고,
 * util 2.0 이 들어가면 두 줄이 모두 출력된다.
 */
public class App {

    public static void main(String[] args) {
        // lib-near → Util.version(): 선택된 util 의 버전이 출력된다.
        System.out.println(Near.info());
        // lib-mid → lib-deep → Util.hello("deep"): util 2.0 에만 있는 메서드다.
        System.out.println(Mid.greet());
    }
}
