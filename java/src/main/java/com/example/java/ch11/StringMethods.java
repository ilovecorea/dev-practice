package com.example.java.ch11;

/**
 * 11편 「Java 11과 17의 String 메서드」
 * trim 은 문자 코드가 U+0020 이하인 문자만 지우므로 엠 공백(U+2003)을 지우지 못한다.
 * strip 은 Character.isWhitespace 가 true 인 문자를 모두 지운다.
 */
public class StringMethods {

    public static void main(String[] args) {
        String s = "  hello  ";
        System.out.println("[" + s.trim() + "]");
        System.out.println("[" + s.strip() + "]");
        System.out.println("   ".isBlank() + " " + "   ".isEmpty());
        System.out.println("ab".repeat(3));
        System.out.println("a\nb\nc".lines().count());
    }
}
