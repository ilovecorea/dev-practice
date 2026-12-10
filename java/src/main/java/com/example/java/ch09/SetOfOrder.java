package com.example.java.ch09;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 9편 「팩토리 메서드의 제약」
 * Set.of 로 만든 Set 의 순회 순서는 JVM 을 새로 실행할 때마다 다를 수 있다.
 * 여러 번 실행해 첫 줄이 바뀌는지 본다. HashSet 의 순서(둘째 줄)는 실행마다 같다.
 * 출력이 실행마다 달라지므로 이 예제는 테스트에서 비교하지 않는다.
 */
public class SetOfOrder {

    public static void main(String[] args) {
        System.out.println(Set.of("apple", "pear", "fig", "kiwi", "plum", "lime"));
        System.out.println(new HashSet<>(List.of("apple", "pear", "fig", "kiwi", "plum", "lime")));
    }
}
