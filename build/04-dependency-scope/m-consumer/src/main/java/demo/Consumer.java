package demo;

import org.apache.commons.lang3.StringUtils;

/**
 * m-lib 하나만 선언한 프로젝트의 클래스다.
 * commons-lang3의 StringUtils 를 직접 쓰지만 pom.xml 에는 commons-lang3를 선언하지 않았다.
 * m-lib 를 거쳐 commons-lang3가 compile 범위로 전달되었으므로 컴파일은 통과한다.
 * 하지만 mvn compile dependency:analyze 는 "Used undeclared dependencies" 경고를 낸다.
 */
public class Consumer {
    public static void main(String[] args) {
        // m-lib 의 클래스와, 전이 의존성 commons-lang3의 클래스를 함께 쓴다.
        System.out.println(StringUtils.upperCase(LibGreeter.greet("Maven")));
    }
}
