package com.example.java.ch09;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 9편 「팩토리 메서드의 제약」
 * List.of, Set.of, Map.of 로 만든 컬렉션은 수정할 수 없다.
 * null 을 넣거나 Set.of, Map.of 에 중복된 값을 넣으면 만드는 순간 예외가 난다.
 */
public class FactoryLimits {

    public static void main(String[] args) {
        List<String> list = List.of("a", "b", "c");
        try { list.add("d"); } catch (RuntimeException e) { System.out.println("add: " + e); }
        try { List.of("a", null); } catch (RuntimeException e) { System.out.println("null: " + e); }
        try { Set.of("a", "a"); } catch (RuntimeException e) { System.out.println("dup: " + e); }
        try { Map.of("a", 1, "a", 2); } catch (RuntimeException e) { System.out.println("dupkey: " + e); }
    }
}
