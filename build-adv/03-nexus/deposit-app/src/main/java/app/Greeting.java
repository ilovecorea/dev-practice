// src/main/java/app/Greeting.java
package app;

import org.apache.commons.text.WordUtils;

/**
 * 업무 프로젝트의 예제 클래스.
 * 외부 라이브러리(Apache Commons Text)를 하나 써서, 빌드 도구가 의존성을
 * 어느 저장소에서 받는지 확인할 수 있게 한다.
 */
public class Greeting {
    /** 낱말마다 첫 글자를 대문자로 바꾼다. 예: "hello parent" 는 "Hello Parent" 가 된다. */
    public static String of(String text) {
        return WordUtils.capitalize(text);
    }
}
