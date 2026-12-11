package com.example.javamid.ch01;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.function.BiFunction;

/**
 * 중급 1편 "람다식 문법" 절. Java 11의 람다식 매개변수 var (JEP 323).
 * 타입을 생략한 매개변수에는 어노테이션을 붙일 수 없지만, var 로 선언한 매개변수에는 붙일 수 있다.
 * Java 8에서는 컴파일되지 않는다(versions/ch01/LambdaVar).
 */
public class LambdaVarParam {
    /** 실습용으로 만든 어노테이션. 매개변수에 붙일 수 있다. */
    @Target(ElementType.PARAMETER)
    @interface Trimmed {
    }

    public static void main(String[] args) {
        BiFunction<String, String, String> join = (@Trimmed var a, @Trimmed var b) -> a.strip() + "-" + b.strip();
        System.out.println(join.apply(" x ", " y "));
    }
}
