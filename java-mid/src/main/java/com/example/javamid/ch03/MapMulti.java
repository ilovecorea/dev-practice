package com.example.javamid.ch03;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 중급 3편 "mapMulti" 절. LTS 버전 기준으로 Java 17부터 쓸 수 있다.
 * 원소 하나를 0개 이상의 원소로 바꾼다. 람다식이 받은 sink 에 원소를 필요한 만큼 넘긴다.
 * "상품:수량" 꼴의 문자열을 수량만큼의 상품 이름으로 바꾼다. 수량이 0인 book 은 결과에 없다.
 * mapMulti 앞의 <String> 은 결과 원소의 타입이다. 컴파일러가 람다식만 보고는 추론하지 못한다.
 * Java 11에서는 컴파일되지 않는다(versions/ch03/MapMulti).
 */
public class MapMulti {
    public static void main(String[] args) {
        List<String> lines = Arrays.asList("pen:2", "book:0", "cup:3");
        List<String> units = lines.stream()
            .<String>mapMulti((line, sink) -> {
                String[] p = line.split(":");
                for (int i = 0; i < Integer.parseInt(p[1]); i++) {
                    sink.accept(p[0]);
                }
            })
            .collect(Collectors.toList());
        System.out.println(units);
    }
}
