package com.example.javamid.ch03;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 중급 3편 "toList와 Collectors.toList" 절.
 * Java 17부터 collect(Collectors.toList()) 대신 toList() 를 쓸 수 있다. 다만 toList() 가 반환하는 목록은 수정할 수 없다.
 *  - Collectors.toList(): 실습에서는 수정할 수 있었지만, API 문서는 수정 가능 여부를 보장하지 않는다.
 *  - toList(): 수정할 수 없고 null 원소를 허용한다.
 *  - Collectors.toUnmodifiableList(): 수정할 수 없고 null 원소가 있으면 NullPointerException 을 던진다.
 * Java 11에서는 toList() 가 없어 컴파일되지 않는다(versions/ch03/ToList).
 */
public class ToListVsCollectors {
    public static void main(String[] args) {
        List<String> a = Stream.of("x", "y").collect(Collectors.toList());
        a.add("z");
        System.out.println(a);
        List<String> b = Stream.of("x", "y").toList();
        try {
            b.add("z");
        } catch (UnsupportedOperationException e) {
            System.out.println("toList: " + e);
        }
        System.out.println(Stream.of("x", null).toList());
        try {
            Stream.of("x", null).collect(Collectors.toUnmodifiableList());
        } catch (NullPointerException e) {
            System.out.println("toUnmodifiableList: " + e);
        }
    }
}
