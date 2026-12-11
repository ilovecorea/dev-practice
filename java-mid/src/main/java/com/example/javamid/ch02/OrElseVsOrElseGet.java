package com.example.javamid.ch02;

import java.util.Optional;

/**
 * 중급 2편 "orElse와 orElseGet의 차이" 절.
 * Java는 메서드를 호출하기 전에 인자를 계산한다. 그래서 orElse(loadDefault()) 는 Optional 에 값이 있어도
 * loadDefault 를 실행한다. orElseGet 은 람다식을 받아 두었다가 값이 없을 때만 호출한다.
 */
public class OrElseVsOrElseGet {
    /** 호출될 때마다 한 줄을 출력한다. 기본값을 만드는 데 비용이 드는 경우를 대신한다. */
    static String loadDefault() {
        System.out.println("  loadDefault 호출");
        return "guest";
    }

    public static void main(String[] args) {
        Optional<String> some = Optional.of("Kim");
        System.out.println("orElse:");
        System.out.println(some.orElse(loadDefault()));
        System.out.println("orElseGet:");
        System.out.println(some.orElseGet(() -> loadDefault()));
    }
}
