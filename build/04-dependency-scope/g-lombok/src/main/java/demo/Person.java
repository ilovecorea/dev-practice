package demo;

import lombok.Getter;

/**
 * Lombok의 @Getter 를 붙인 클래스다. 컴파일할 때 Lombok 어노테이션 프로세서가 getName() 을 만든다.
 * 프로세서가 실행되지 않으면 getName() 이 없어 LombokMain 이 "cannot find symbol" 오류로 컴파일되지 않는다.
 */
@Getter
public class Person {
    private final String name;

    public Person(String name) {
        this.name = name;
    }
}
