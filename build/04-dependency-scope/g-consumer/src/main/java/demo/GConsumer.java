package demo;

import org.apache.commons.lang3.StringUtils;

/**
 * m-lib 를 거쳐 들어온 commons-lang3를 직접 쓰는 클래스다.
 * m-lib 의 POM에서 commons-lang3가 compile 범위이므로, Gradle에서도 컴파일 클래스패스에 들어가 컴파일된다.
 */
public class GConsumer {
    public static void main(String[] args) {
        System.out.println(StringUtils.upperCase(LibGreeter.greet("Gradle")));
    }
}
