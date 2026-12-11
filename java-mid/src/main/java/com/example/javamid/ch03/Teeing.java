package com.example.javamid.ch03;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 중급 3편 "teeing" 절. Java 12에서 추가되어, LTS 버전 기준으로 Java 17부터 쓸 수 있다.
 * 원소를 두 Collector 에 똑같이 넘기고, 두 결과를 세 번째 인자의 함수로 합친다.
 * 점수 목록의 개수와 합계를 한 번에 구해 평균을 계산한다. 정수 나눗셈이라 평균은 77이다.
 * Java 11에서는 컴파일되지 않는다(versions/ch03/Teeing).
 */
public class Teeing {
    public static void main(String[] args) {
        List<Integer> scores = Arrays.asList(70, 85, 90, 65);
        String summary = scores.stream().collect(Collectors.teeing(
            Collectors.counting(),
            Collectors.summingInt(s -> s),
            (count, sum) -> count + "명, 평균 " + (sum / count)));
        System.out.println(summary);
    }
}
