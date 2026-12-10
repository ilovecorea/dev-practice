package com.example.java.ch09;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 9편 「Map의 default 메서드」
 * Java 7 방식(null 검사), merge, getOrDefault, computeIfAbsent 로 단어를 세고 길이별로 묶는다.
 */
public class MapDefaultMethods {

    public static void main(String[] args) {
        String[] words = { "pear", "apple", "fig", "apple", "kiwi", "pear", "apple" };

        // Java 7 방식: get 이 null 을 돌려주는지 직접 검사한다.
        Map<String, Integer> old = new TreeMap<>();
        for (String w : words) {
            Integer c = old.get(w);
            old.put(w, c == null ? 1 : c + 1);
        }
        System.out.println(old);

        // merge: 키가 없으면 1 을 넣고, 있으면 기존 값과 1 을 더한다.
        Map<String, Integer> count = new TreeMap<>();
        for (String w : words) {
            count.merge(w, 1, Integer::sum);
        }
        System.out.println(count);
        System.out.println(count.getOrDefault("plum", 0));

        // computeIfAbsent: 키가 없으면 새 리스트를 넣고, 그 키의 리스트를 돌려준다.
        Map<Integer, List<String>> byLength = new TreeMap<>();
        for (String w : count.keySet()) {
            byLength.computeIfAbsent(w.length(), k -> new ArrayList<>()).add(w);
        }
        System.out.println(byLength);
    }
}
