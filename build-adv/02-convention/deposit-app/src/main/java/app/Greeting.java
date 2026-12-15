// src/main/java/app/Greeting.java
package app;

import org.apache.commons.text.WordUtils;

/**
 * 업무 프로젝트의 코드. Maven 과 Gradle 에서 같은 코드를 쓴다.
 * Apache Commons Text 의 WordUtils 로 낱말마다 첫 글자를 대문자로 바꾼다.
 */
public class Greeting {
    /** "hello parent" 를 넘기면 "Hello Parent" 를 돌려준다. */
    public static String of(String text) {
        return WordUtils.capitalize(text);
    }
}
