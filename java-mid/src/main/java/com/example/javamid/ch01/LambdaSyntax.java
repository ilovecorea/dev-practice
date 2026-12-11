package com.example.javamid.ch01;

import java.util.Comparator;
import java.util.function.Function;

/**
 * 중급 1편 "람다식 문법" 절.
 * 람다식을 적는 네 가지 꼴이다. 글에는 선언만 있고, 아래 출력은 네 람다식을 한 번씩 호출한 결과다.
 */
public class LambdaSyntax {
    public static void main(String[] args) {
        Runnable hello = () -> System.out.println("hello");          // 매개변수 없음
        Function<String, Integer> length = s -> s.length();          // 매개변수 하나: 괄호 생략
        Comparator<String> byLength = (a, b) -> a.length() - b.length();
        Comparator<String> byLength2 = (String a, String b) -> {     // 타입을 적고 본문을 블록으로
            int diff = a.length() - b.length();
            return diff;
        };

        hello.run();
        System.out.println(length.apply("lambda"));
        System.out.println(byLength.compare("Kim", "Park"));
        System.out.println(byLength2.compare("Park", "Kim"));
    }
}
