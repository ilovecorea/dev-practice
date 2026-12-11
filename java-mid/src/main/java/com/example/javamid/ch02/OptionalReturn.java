package com.example.javamid.ch02;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 중급 2편 "null 반환과 Optional" 절.
 * 반환 타입을 Optional<String> 으로 바꾸면, 호출하는 쪽은 값이 없을 수 있다는 사실을 타입만 보고 알 수 있다.
 * 값을 꺼내려면 값이 없을 때 쓸 기본값을 orElse 로 정해야 한다.
 */
public class OptionalReturn {
    static Map<String, String> nicknames = new HashMap<>();

    /** 별명이 없으면 빈 Optional 을 반환한다. */
    static Optional<String> findNickname(String id) {
        return Optional.ofNullable(nicknames.get(id));
    }

    public static void main(String[] args) {
        nicknames.put("kim", "kimchi");
        System.out.println(findNickname("kim").map(String::toUpperCase).orElse("(없음)"));
        System.out.println(findNickname("lee").map(String::toUpperCase).orElse("(없음)"));
    }
}
