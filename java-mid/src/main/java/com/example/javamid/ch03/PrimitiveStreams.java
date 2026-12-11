package com.example.javamid.ch03;

import java.util.Arrays;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 중급 3편 "기본형 스트림" 절.
 * IntStream 은 int 값을 Integer 객체로 바꾸지 않고 그대로 다룬다.
 *  - mapToInt: Stream<String> 을 IntStream 으로 바꾼다.
 *  - average: 빈 스트림이면 평균이 없으므로 OptionalDouble 을 반환한다.
 *  - summaryStatistics: 개수, 합계, 최솟값, 평균, 최댓값을 한 번에 계산한다.
 *  - boxed: int 값을 Integer 객체로 바꿔 Stream<Integer> 로 만든다.
 */
public class PrimitiveStreams {
    public static void main(String[] args) {
        System.out.println(IntStream.rangeClosed(1, 100).sum());
        List<String> words = Arrays.asList("stream", "map", "filter");
        System.out.println(words.stream().mapToInt(String::length).average());
        IntSummaryStatistics st = words.stream().mapToInt(String::length).summaryStatistics();
        System.out.println(st);
        System.out.println(IntStream.of(3, 1, 2).boxed().collect(Collectors.toList()));
    }
}
