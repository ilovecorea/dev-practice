package com.example.java.ch08;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 8편 「다이아몬드 연산자와 익명 클래스」
 * Java 11부터는 익명 클래스를 만들 때도 <> 로 타입 인수를 생략할 수 있다.
 */
public class DiamondAnonymous {

    public static void main(String[] args) {
        Comparator<String> byLength = new Comparator<>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        };
        List<String> words = new ArrayList<>(List.of("pear", "fig", "apple"));
        words.sort(byLength);
        System.out.println(words);
    }
}
