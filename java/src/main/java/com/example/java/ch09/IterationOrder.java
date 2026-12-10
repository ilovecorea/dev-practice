package com.example.java.ch09;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * 9편 「구현 클래스별 순회 순서」
 * Set 은 구현 클래스마다 순회 순서가 다르다.
 * HashSet 은 해시 값 순서, LinkedHashSet 은 넣은 순서, TreeSet 은 정렬 순서로 순회한다.
 */
public class IterationOrder {

    public static void main(String[] args) {
        String[] words = { "pear", "apple", "fig", "apple", "kiwi" };
        List<String> list = new ArrayList<>(Arrays.asList(words));
        Set<String> hash = new HashSet<>(list);
        Set<String> linked = new LinkedHashSet<>(list);
        Set<String> tree = new TreeSet<>(list);

        System.out.println("ArrayList     " + list);
        System.out.println("HashSet       " + hash);
        System.out.println("LinkedHashSet " + linked);
        System.out.println("TreeSet       " + tree);
    }
}
