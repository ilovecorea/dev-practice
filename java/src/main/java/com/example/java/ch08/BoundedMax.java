package com.example.java.ch08;

import java.util.Arrays;
import java.util.List;

/**
 * 8편 「제한된 타입 매개변수」
 * T 를 Comparable<T> 를 구현한 타입으로 제한했으므로 메서드 안에서 compareTo 를 호출할 수 있다.
 */
public class BoundedMax {

    static <T extends Comparable<T>> T max(List<T> list) {
        T best = list.get(0);
        for (T t : list) {
            if (t.compareTo(best) > 0) {
                best = t;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        System.out.println(max(Arrays.asList(3, 9, 4)));               // 9
        System.out.println(max(Arrays.asList("pear", "apple", "fig"))); // pear (사전 순으로 가장 뒤)
    }
}
