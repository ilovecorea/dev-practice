package com.example.java.ch05;

import java.util.function.BiFunction;

/**
 * 5편 「람다 매개변수의 var」
 * Java 11부터는 람다 매개변수에도 var 를 쓸 수 있다.
 */
public class LambdaVar {

    public static void main(String[] args) {
        BiFunction<Integer, Integer, Integer> add = (var p, var q) -> p + q;
        System.out.println(add.apply(1, 2)); // 3
    }
}
