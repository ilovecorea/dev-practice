package com.example.javamid.ch01;

import java.util.function.Function;

/**
 * 중급 1편 "함수 합성" 절.
 * andThen 은 자신을 먼저 적용하고 인자로 받은 함수를 나중에 적용한다. compose 는 순서가 반대다.
 */
public class FunctionCompose {
    public static void main(String[] args) {
        Function<Integer, Integer> plus1 = x -> x + 1;
        Function<Integer, Integer> times2 = x -> x * 2;
        System.out.println(plus1.andThen(times2).apply(3));   // (3 + 1) * 2
        System.out.println(plus1.compose(times2).apply(3));   // (3 * 2) + 1
    }
}
