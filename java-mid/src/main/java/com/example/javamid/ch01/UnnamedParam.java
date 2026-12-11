package com.example.javamid.ch01;

import java.util.Map;
import java.util.TreeMap;

/**
 * 중급 1편 "람다식 문법" 절. Java 22에서 정식 도입된 이름 없는 변수 _ (JEP 456).
 * Map 의 forEach 에 키와 값을 받는 람다식을 넘기고 값만 더한다. 쓰지 않는 키는 _ 로 적는다.
 * total 을 배열로 선언한 이유는 Capture 예제("변수 캡처" 절)에 있다.
 * Java 21과 그 이전 버전에서는 컴파일되지 않는다(versions/ch01/Underscore).
 */
public class UnnamedParam {
    public static void main(String[] args) {
        Map<String, Integer> stock = new TreeMap<>(Map.of("apple", 3, "pear", 0, "fig", 5));
        int[] total = { 0 };
        stock.forEach((_, qty) -> total[0] += qty);
        System.out.println(total[0]);
    }
}
