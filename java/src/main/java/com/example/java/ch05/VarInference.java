package com.example.java.ch05;

import java.util.ArrayList;

/**
 * 5편 「var로 지역 변수 타입 추론하기」
 * 컴파일러가 초기값을 보고 list 는 ArrayList<String>, n 은 int, total 은 long 으로 정한다.
 * 글의 코드는 빈 리스트를 순회하므로 아무것도 출력하지 않는다.
 */
public class VarInference {

    public static void main(String[] args) {
        var list = new ArrayList<String>();
        var n = 10;
        var total = 10L;
        for (var s : list) {
            System.out.println(s);
        }

        // 글에는 없는 줄: 컴파일러가 정한 타입을 눈으로 확인한다.
        System.out.println(((Object) n).getClass().getSimpleName());     // Integer (int 를 박싱한 타입)
        System.out.println(((Object) total).getClass().getSimpleName()); // Long
    }
}
