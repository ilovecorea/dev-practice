package com.example.javamid.ch02;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 중급 2편 "Java 11의 Optional 메서드" 절.
 * LTS 버전 기준으로 Java 11부터 쓸 수 있는 isEmpty, ifPresentOrElse, or, stream, orElseThrow() 다.
 *  - or: 값이 없을 때만 다른 Optional 을 반환하는 함수를 호출한다. 캐시에서 찾고 없으면 DB에서 찾는 순서를 적을 수 있다.
 *  - stream: 값이 있으면 원소가 하나인 스트림을, 없으면 빈 스트림을 반환한다. flatMap 과 함께 쓰면 값이 있는 것만 남는다.
 * Java 8에서는 컴파일되지 않는다(versions/ch02/Optional11).
 */
public class Optional11 {
    static Optional<String> fromCache(String id) { return Optional.empty(); }
    static Optional<String> fromDb(String id) {
        System.out.println("  fromDb 호출");
        return Optional.of("db-" + id);
    }

    public static void main(String[] args) {
        Optional<String> none = Optional.empty();
        System.out.println(none.isEmpty());
        none.ifPresentOrElse(v -> System.out.println("값: " + v), () -> System.out.println("값 없음"));
        System.out.println(fromCache("kim").or(() -> fromDb("kim")).get());
        System.out.println(Optional.of("Kim").orElseThrow());
        List<Optional<String>> list = Arrays.asList(Optional.of("a"), Optional.empty(), Optional.of("b"));
        list.stream().flatMap(Optional::stream).forEach(System.out::println);
    }
}
