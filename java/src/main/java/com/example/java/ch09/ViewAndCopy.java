package com.example.java.ch09;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 9편 「기존 방식과 List.of의 동작 차이」
 * Collections.unmodifiableList 는 원본을 감싼 뷰라서 원본이 바뀌면 함께 바뀐다.
 * List.copyOf 는 복사본이라서 원본이 바뀌어도 그대로다.
 */
public class ViewAndCopy {

    public static void main(String[] args) {
        List<String> source = new ArrayList<>(Arrays.asList("a", "b"));
        List<String> view = Collections.unmodifiableList(source);
        List<String> copy = List.copyOf(source);
        source.add("c");
        System.out.println("view " + view);
        System.out.println("copy " + copy);
    }
}
