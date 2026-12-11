package com.example.javamid.ch03;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 중급 3편 "지연 평가" 절.
 * 중간 연산은 최종 연산을 호출하기 전까지 실행되지 않는다. 그래서 첫 줄이 "최종 연산 전" 이다.
 * 최종 연산을 호출하면 원소가 하나씩 파이프라인 끝까지 간다. bb 는 filter 를 통과하자마자 map 으로 넘어간다.
 * limit(2) 로 결과가 두 개 모이면 처리를 멈추므로, dd 와 eee 는 filter 에도 들어가지 않는다.
 */
public class Lazy {
    public static void main(String[] args) {
        Stream<String> s = Stream.of("a", "bb", "ccc", "dd", "eee")
            .filter(x -> { System.out.println("filter " + x); return x.length() > 1; })
            .map(x -> { System.out.println("map " + x); return x.toUpperCase(); });
        System.out.println("최종 연산 전");
        List<String> r = s.limit(2).collect(Collectors.toList());
        System.out.println(r);
    }
}
