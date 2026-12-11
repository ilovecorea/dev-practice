package com.example.javamid.ch02;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * 중급 2편 "값 꺼내기" 절.
 * 값이 없을 때의 동작을 orElse(기본값), orElseGet(기본값을 만드는 함수), orElseThrow(던질 예외) 가운데 하나로 정한다.
 * get 은 값이 없으면 NoSuchElementException 을 던진다.
 */
public class OptionalGet {
    public static void main(String[] args) {
        Optional<String> some = Optional.of("Kim");
        Optional<String> none = Optional.empty();
        System.out.println(some.get());
        System.out.println(none.orElse("guest"));
        System.out.println(none.orElseGet(() -> "guest-" + 1));
        try {
            none.get();
        } catch (NoSuchElementException e) {
            System.out.println("get: " + e);
        }
        try {
            none.orElseThrow(() -> new IllegalArgumentException("회원 없음"));
        } catch (IllegalArgumentException e) {
            System.out.println("orElseThrow: " + e);
        }
    }
}
