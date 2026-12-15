package demo;

import org.apache.commons.lang3.StringUtils;

/**
 * lib 의 Greeter 를 사용하는 애플리케이션이다.
 * Maven 실습의 m-consumer 처럼 commons-lang3의 StringUtils 를 직접 쓴다.
 * 실행하면 HELLO, GRADLE 을 출력한다.
 */
public class App {
    public static void main(String[] args) {
        System.out.println(StringUtils.upperCase(Greeter.greet("Gradle")));
    }
}
