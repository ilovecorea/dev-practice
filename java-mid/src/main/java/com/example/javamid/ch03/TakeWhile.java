package com.example.javamid.ch03;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 중급 3편 "takeWhile과 dropWhile" 절. LTS 버전 기준으로 Java 11부터 쓸 수 있다.
 *  - takeWhile: 조건을 만족하는 동안 받고, 처음으로 만족하지 않는 원소(31)에서 멈춘다. 그 뒤의 24는 받지 않는다.
 *  - dropWhile: 조건을 만족하는 동안 버리고, 처음으로 만족하지 않는 원소부터 나머지를 받는다.
 *  - filter: 모든 원소를 검사하므로 24도 결과에 들어간다.
 * 마지막 줄은 Java 11부터 쓸 수 있는, 계속할 조건을 받는 Stream.iterate 다.
 * Java 8에서는 컴파일되지 않는다(versions/ch03/TakeWhile).
 */
public class TakeWhile {
    public static void main(String[] args) {
        List<Integer> temps = Arrays.asList(18, 21, 25, 31, 24, 33);
        System.out.println(temps.stream().takeWhile(t -> t < 30).collect(Collectors.toList()));
        System.out.println(temps.stream().dropWhile(t -> t < 30).collect(Collectors.toList()));
        System.out.println(temps.stream().filter(t -> t < 30).collect(Collectors.toList()));
        System.out.println(Stream.iterate(1, n -> n <= 100, n -> n * 2).collect(Collectors.toList()));
    }
}
