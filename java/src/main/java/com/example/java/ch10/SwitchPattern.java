package com.example.java.ch10;

/**
 * 10편 「switch의 패턴 매칭」
 * Java 21부터는 case 에 타입 패턴을 적어 값의 타입에 따라 분기한다.
 * when 조건이 붙은 case 를 조건이 없는 같은 타입의 case 보다 위에 적어야 한다.
 */
public class SwitchPattern {

    static String describe(Object o) {
        return switch (o) {
            case null -> "null";
            case Integer i when i > 100 -> "big Integer " + i;
            case Integer i -> "Integer " + i;
            case String s -> "String " + s.length();
            default -> "other " + o.getClass().getSimpleName();
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(7));
        System.out.println(describe(500));
        System.out.println(describe("hello"));
        System.out.println(describe(3.5));
        System.out.println(describe(null));
    }
}
