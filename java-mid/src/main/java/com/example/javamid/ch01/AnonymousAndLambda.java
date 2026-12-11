package com.example.javamid.ch01;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 중급 1편 "익명 클래스와 람다식" 절.
 * 이름 목록을 글자 수 순서로 정렬한다. 같은 정렬을 Java 7 방식의 익명 클래스와 람다식으로 한 번씩 적는다.
 * 두 방법 모두 [Kim, Lee, Park, Seo-yeon] 을 출력한다.
 */
public class AnonymousAndLambda {
    public static void main(String[] args) {
        // Java 7 방식: Comparator 를 구현하는 익명 클래스를 만든다. 정렬 기준은 compare 안의 한 줄뿐이다.
        List<String> names = new ArrayList<>(Arrays.asList("Park", "Kim", "Seo-yeon", "Lee"));
        Collections.sort(names, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });
        System.out.println(names);

        // 람다식: (a, b) 는 compare 의 매개변수이고, -> 뒤는 메서드 본문이다.
        // names.sort 가 Comparator<String> 을 받으므로 컴파일러는 a 와 b 를 String 으로 추론한다.
        names = new ArrayList<>(Arrays.asList("Park", "Kim", "Seo-yeon", "Lee"));
        names.sort((a, b) -> Integer.compare(a.length(), b.length()));
        System.out.println(names);
    }
}
