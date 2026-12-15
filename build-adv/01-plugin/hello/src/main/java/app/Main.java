// src/main/java/app/Main.java
package app;

import org.apache.commons.text.WordUtils;

/**
 * 실습용 애플리케이션. Maven 과 Gradle 에서 같은 코드를 쓴다.
 * Apache Commons Text 의 WordUtils 로 낱말마다 첫 글자를 대문자로 바꿔 출력한다.
 * 실행하면 "Hello Build Plugin" 이 출력된다.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println(WordUtils.capitalize("hello build plugin"));
    }
}
