package com.example.java.ch07;

/**
 * 7편 「private 메서드」
 * Java 11부터는 인터페이스에 private 메서드를 선언해, 여러 default 메서드가 같은 코드를 함께 쓰게 할 수 있다.
 */
public class PrivateInterfaceMethod {

    interface Formatter {
        default String bold(String s) {
            return wrap(s, "**");
        }

        default String code(String s) {
            return wrap(s, "`");
        }

        private String wrap(String s, String mark) {   // 인터페이스 밖에서는 호출할 수 없다
            return mark + s + mark;
        }
    }

    public static void main(String[] args) {
        Formatter f = new Formatter() {};
        System.out.println(f.bold("Java"));  // **Java**
        System.out.println(f.code("javac")); // `javac`
    }
}
