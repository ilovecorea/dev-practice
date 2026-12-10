package com.example.java.ch06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 6편 「지역 record」
 * 메서드 안에서만 쓰는 데이터 묶음은 그 메서드 안에 record 로 선언할 수 있다.
 */
public class LocalRecord {

    public static void main(String[] args) {
        record Score(String name, int value) {}
        var scores = new ArrayList<>(List.of(new Score("Kim", 80), new Score("Lee", 95)));
        scores.sort(Comparator.comparingInt(Score::value).reversed());
        System.out.println(scores.get(0));
    }
}
