package com.example.java.ch10;

/**
 * 10편 「null 처리」
 * case null 이 없는 switch 는 default 가 있어도 null 을 받으면 NullPointerException 을 던진다.
 * null 을 default 와 같이 처리하려면 case null, default 로 적는다.
 * 글의 코드는 예외로 프로그램이 끝나지만, 여기서는 예외를 잡아 출력한다.
 */
public class SwitchNull {

    static String describe(Object o) {
        return switch (o) {
            case Integer i -> "Integer " + i;
            default -> "other";
        };
    }

    static String describeNullSafe(Object o) {
        return switch (o) {
            case Integer i -> "Integer " + i;
            case null, default -> "other";
        };
    }

    public static void main(String[] args) {
        try {
            describe(null);
        } catch (NullPointerException e) {
            System.out.println("NullPointerException");
        }
        System.out.println(describeNullSafe(null));
    }
}
