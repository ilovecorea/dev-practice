package com.example.javamid.ch03;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 중급 3편 "거르고 바꾸는 중간 연산" 절.
 * flatMap 은 원소마다 만든 스트림을 이어 붙여 스트림 하나로 만든다. 주문 세 건의 상품 목록을 하나로 잇고,
 * distinct 로 중복을 없앤 뒤 역순으로 정렬한다.
 * 둘째 줄은 Stream.iterate 로 만든 무한 스트림에서 limit 으로 다섯 개만 받은 결과다.
 */
public class FlatMapDistinct {
    public static void main(String[] args) {
        List<List<String>> orders = Arrays.asList(
            Arrays.asList("pen", "ink"),
            Arrays.asList("book"),
            Arrays.asList("pen", "cup"));
        List<String> items = orders.stream()
            .flatMap(List::stream)
            .distinct()
            .sorted(Comparator.reverseOrder())
            .collect(Collectors.toList());
        System.out.println(items);
        System.out.println(Stream.iterate(1, n -> n * 2).limit(5).collect(Collectors.toList()));
    }
}
