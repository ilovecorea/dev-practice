package com.example.java.ch08;

import java.util.ArrayList;
import java.util.List;

/**
 * 8편 「가변 인수와 @SafeVarargs」
 * listOf 는 인수를 리스트에 옮겨 담기만 하므로 안전하다. 그래서 @SafeVarargs 로 경고를 끈다.
 * private 인스턴스 메서드에 @SafeVarargs 를 붙이는 것은 Java 11부터 된다.
 */
public class SafeVarargsDemo {

    @SafeVarargs
    private <T> List<T> listOf(T... items) {
        List<T> list = new ArrayList<>();
        for (T item : items) {
            list.add(item);
        }
        return list;
    }

    public static void main(String[] args) {
        System.out.println(new SafeVarargsDemo().listOf("a", "b", "c"));
    }
}
