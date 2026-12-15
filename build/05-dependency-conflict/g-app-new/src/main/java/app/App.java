package app;

import near.Near;
import newer.New;

/**
 * util:3.0 실습용 애플리케이션이다. lib-new 와 lib-near 의 메서드를 차례로 호출한다.
 * Gradle 이 util 3.0 을 고르면 첫 호출은 성공하고, 두 번째 호출(Util.version())에서 NoSuchMethodError 가 발생한다.
 */
public class App {

    public static void main(String[] args) {
        // lib-new → Util.hello("new"): util 3.0 에 있는 메서드다.
        System.out.println(New.greet());
        // lib-near → Util.version(): util 3.0 에서 지운 메서드다.
        System.out.println(Near.info());
    }
}
