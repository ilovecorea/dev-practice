package com.example.java.ch05;

import java.util.ArrayList;

/**
 * 5편 「var와 다이아몬드 연산자」
 * var 와 <> 를 함께 쓰고 생성자 인수가 없으면 타입 인수가 Object 로 정해진다.
 * 그래서 숫자와 문자열을 함께 넣어도 컴파일된다.
 */
public class VarDiamond {

    public static void main(String[] args) {
        var objs = new ArrayList<>();
        objs.add(1);
        objs.add("two");
        System.out.println(objs); // [1, two]
    }
}
