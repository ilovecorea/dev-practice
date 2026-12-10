package com.example.java.ch10;

/**
 * 10편 「instanceof의 타입 패턴」
 * Java 8 방식이다. instanceof 로 타입을 검사한 뒤, 같은 타입으로 형 변환한 값을 새 변수에 담는다.
 */
public class InstanceofCast {

    static String describe(Object o) {
        if (o instanceof String) {
            String s = (String) o;
            return "String " + s.length();
        }
        if (o instanceof Integer) {
            Integer i = (Integer) o;
            return "Integer " + (i + 1);
        }
        return "other";
    }

    public static void main(String[] args) {
        System.out.println(describe("hello") + ", " + describe(41) + ", " + describe(3.5));
    }
}
