package com.example.javamid.ch01;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 중급 1편 "메서드 참조" 절.
 * 메서드 참조의 네 종류를 한 번씩 쓴다.
 *  - 정적 메서드: Integer::parseInt
 *  - 특정 객체의 인스턴스 메서드: prefix::concat, System.out::println
 *  - 임의 객체의 인스턴스 메서드: String::toUpperCase (첫 번째 매개변수가 메서드를 호출할 대상이 된다)
 *  - 생성자: ArrayList::new, StringBuilder::new (대상 타입의 추상 메서드에 맞는 생성자가 선택된다)
 */
public class MethodReferences {
    public static void main(String[] args) {
        Function<String, Integer> parse = Integer::parseInt;
        String prefix = "Mr. ";
        Function<String, String> greet = prefix::concat;
        Function<String, String> upper = String::toUpperCase;
        Supplier<List<String>> newList = ArrayList::new;
        Function<String, StringBuilder> builder = StringBuilder::new;

        System.out.println(parse.apply("42") + 1);
        System.out.println(greet.apply("Kim"));
        System.out.println(upper.apply("lee"));
        System.out.println(newList.get());
        System.out.println(builder.apply("abc").reverse());
        List<String> names = Arrays.asList("Kim", "Lee");
        names.forEach(System.out::println);   // 람다식으로 적으면 n -> System.out.println(n)
    }
}
