package com.example.javamid.ch03;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 중급 3편 "스트림 파이프라인" 절.
 * 파이프라인은 소스(names.stream()), 중간 연산(filter, map, sorted), 최종 연산(collect) 하나로 이루어진다.
 * 이름 목록에서 네 글자 이하인 이름만 골라 대문자로 바꾸고 정렬한다. 스트림은 소스인 names 를 바꾸지 않는다.
 * 마지막 출력은 같은 작업을 Java 7 방식의 for 문으로 적은 결과다.
 */
public class Pipeline {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Park", "kim", "Seo-yeon", "lee", "Choi");
        List<String> result = names.stream()
            .filter(n -> n.length() <= 4)
            .map(String::toUpperCase)
            .sorted()
            .collect(Collectors.toList());
        System.out.println(result);
        System.out.println(names);

        // Java 7 방식: 임시 목록을 만들고, 조건 검사와 변환과 정렬을 차례로 적는다.
        List<String> result7 = new ArrayList<>();
        for (String n : names) {
            if (n.length() <= 4) {
                result7.add(n.toUpperCase());
            }
        }
        Collections.sort(result7);
        System.out.println(result7);
    }
}
