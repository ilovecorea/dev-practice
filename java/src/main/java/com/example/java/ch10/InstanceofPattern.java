package com.example.java.ch10;

/**
 * 10편 「instanceof의 타입 패턴」, 「패턴 변수의 범위」
 * o instanceof String s 는 o 가 String 이면 형 변환한 값을 패턴 변수 s 에 담는다.
 * 패턴 변수는 패턴이 맞았다고 컴파일러가 확정할 수 있는 곳에서만 쓸 수 있다.
 */
public class InstanceofPattern {

    static String describe(Object o) {
        if (o instanceof String s && !s.isEmpty()) {   // && 뒤에서는 s 를 쓸 수 있다
            return "String " + s.length();
        }
        if (o instanceof Integer i) {
            return "Integer " + (i + 1);
        }
        return "other";
    }

    static int length(Object o) {
        if (!(o instanceof String s)) {
            return -1;
        }
        return s.length();   // 여기까지 왔다면 o 는 반드시 String 이므로 s 를 쓸 수 있다
    }

    public static void main(String[] args) {
        System.out.println(describe("hello") + ", " + describe(41) + ", " + describe("") + ", " + describe(3.5));
        System.out.println(length("abc") + " " + length(7)); // 3 -1
    }
}
