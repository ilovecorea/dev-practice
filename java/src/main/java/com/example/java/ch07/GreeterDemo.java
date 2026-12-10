package com.example.java.ch07;

/**
 * 7편 「default 메서드와 static 메서드」
 * Greeter 에는 추상 메서드 name, default 메서드 greet, static 메서드 of 가 있다.
 * static 메서드는 Greeter.of(…) 처럼 인터페이스 이름으로 호출한다.
 */
public class GreeterDemo {

    interface Greeter {
        String name();

        default String greet() {
            return "Hello, " + name();
        }

        static Greeter of(String name) {
            return () -> name;   // 람다로 Greeter 를 구현한 객체를 만든다
        }
    }

    public static void main(String[] args) {
        System.out.println(Greeter.of("Kim").greet()); // Hello, Kim
    }
}
