package com.example.javamid.ch01;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * 중급 1편 "java.util.function 표준 인터페이스" 절.
 * 자주 쓰는 표준 함수형 인터페이스 일곱 개에 람다식을 대입하고 한 번씩 호출한다.
 * IntPredicate 는 int 값을 그대로 받으므로 오토박싱이 일어나지 않는다.
 */
public class StandardInterfaces {
    public static void main(String[] args) {
        Function<String, Integer> length = s -> s.length();           // 값을 받아 다른 값을 반환
        Supplier<List<String>> newList = () -> new ArrayList<>();     // 받는 값 없이 값을 반환
        Consumer<String> print = s -> System.out.println("hello " + s); // 값을 받고 반환하지 않음
        Predicate<String> isEmpty = s -> s.isEmpty();                 // 값을 받아 boolean 을 반환
        BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;  // 값 두 개를 받아 값을 반환
        UnaryOperator<String> upper = s -> s.toUpperCase();           // 받은 타입과 같은 타입을 반환
        IntPredicate even = n -> n % 2 == 0;                          // int 를 받아 boolean 을 반환

        System.out.println(length.apply("lambda"));
        System.out.println(newList.get().size());
        print.accept("Kim");
        System.out.println(isEmpty.test(""));
        System.out.println(add.apply(2, 3));
        System.out.println(upper.apply("java"));
        System.out.println(even.test(4));
    }
}
