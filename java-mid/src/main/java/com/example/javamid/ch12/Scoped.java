package com.example.javamid.ch12;

/**
 * 중급 12편 "Java 25의 ScopedValue" 절 (JEP 506).
 * ScopedValue 는 정해진 범위 안에서만 읽을 수 있는 값이다. where(USER, 값).run(작업) 이 실행되는 동안에만
 * USER.get() 으로 값을 읽을 수 있고, run 이 끝나면 연결(바인딩)이 풀린다.
 * audit() 은 인자를 받지 않지만 같은 범위 안에서 호출되어 값을 읽는다.
 * Java 21에서는 미리보기 API라서 컴파일되지 않는다(versions/ch12/Scoped).
 */
public class Scoped {
    static final ScopedValue<String> USER = ScopedValue.newInstance();

    public static void main(String[] args) throws InterruptedException {
        ScopedValue.where(USER, "teller01").run(() -> {
            System.out.println("요청 처리: " + USER.get());
            audit();
        });
        System.out.println("범위 밖: " + USER.isBound());
    }

    static void audit() {
        System.out.println("감사 기록: " + USER.get());
    }
}
