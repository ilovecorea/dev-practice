package com.example.java.ch08;

import java.util.Arrays;
import java.util.List;

/**
 * 8편 「제네릭 메서드」
 * 컴파일러는 호출할 때 넘긴 인수로 T 를 추론한다. 타입 인수를 직접 적을 때는 메서드 이름 앞에 적는다.
 */
public class GenMethod {

    static <T> T first(List<T> list) {
        return list.get(0);
    }

    public static void main(String[] args) {
        String s = first(Arrays.asList("a", "b"));
        Integer n = GenMethod.<Integer>first(Arrays.asList(1, 2));
        System.out.println(s + " " + n);
    }
}
