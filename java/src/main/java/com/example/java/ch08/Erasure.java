package com.example.java.ch08;

import java.util.ArrayList;
import java.util.List;

/**
 * 8편 「런타임 타입 정보」
 * ArrayList<String> 과 ArrayList<Integer> 의 클래스는 같다. 타입 인수 정보는 실행 중에 남아 있지 않다.
 */
public class Erasure {

    public static void main(String[] args) {
        List<String> strings = new ArrayList<>();
        List<Integer> ints = new ArrayList<>();
        System.out.println(strings.getClass() == ints.getClass());
        System.out.println(strings.getClass().getName());
    }
}
