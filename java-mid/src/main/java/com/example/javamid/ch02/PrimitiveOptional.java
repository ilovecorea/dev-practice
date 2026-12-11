package com.example.javamid.ch02;

import java.util.OptionalInt;

/**
 * 중급 2편 "기본형 Optional" 절.
 * OptionalInt 는 int 값을 오토박싱 없이 그대로 담는다. 값은 get 이 아니라 getAsInt 로 꺼낸다.
 */
public class PrimitiveOptional {
    public static void main(String[] args) {
        OptionalInt max = OptionalInt.of(42);
        OptionalInt none = OptionalInt.empty();
        System.out.println(max.getAsInt() + " " + none.orElse(-1));
        System.out.println(max + " " + none);
    }
}
