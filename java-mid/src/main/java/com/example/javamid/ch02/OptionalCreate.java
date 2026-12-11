package com.example.javamid.ch02;

import java.util.Optional;

/**
 * 중급 2편 "Optional 만들기" 절.
 * 값이 반드시 있으면 Optional.of, null 일 수 있으면 Optional.ofNullable, 값이 없으면 Optional.empty 로 만든다.
 * Optional.of 에 null 을 넘기면 NullPointerException 이 발생한다.
 * 글에서는 이 예외가 main 밖으로 나가 스택 트레이스가 출력된다. 여기서는 예외를 잡아 종류만 출력한다.
 */
public class OptionalCreate {
    public static void main(String[] args) {
        Optional<String> a = Optional.of("Kim");
        Optional<String> b = Optional.ofNullable(null);
        Optional<String> c = Optional.empty();
        System.out.println(a + " " + b + " " + c);
        System.out.println(a.isPresent() + " " + b.isPresent());
        try {
            Optional<String> d = Optional.of(null);
        } catch (NullPointerException e) {
            System.out.println("Optional.of(null): " + e.getClass().getName());
        }
    }
}
