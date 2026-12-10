package com.example.java.ch09;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 9편 「순서 있는 컬렉션」
 * Java 21부터는 List, LinkedHashSet, LinkedHashMap 에서 같은 메서드로 첫 요소와 마지막 요소를 다룬다.
 */
public class SequencedCollections {

    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("a", "b", "c"));
        System.out.println(list.getFirst() + " " + list.getLast());
        System.out.println(list.reversed());
        list.addFirst("z");
        System.out.println(list);

        LinkedHashSet<String> set = new LinkedHashSet<>(List.of("a", "b", "c"));
        set.addFirst("c");   // 이미 있는 c 를 맨 앞으로 옮긴다
        System.out.println(set + " " + set.getLast());

        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.putFirst("z", 0);
        System.out.println(map + " " + map.firstEntry() + " " + map.lastEntry());
        System.out.println(map.reversed());
    }
}
