package com.example.java.ch05;

import java.util.List;

/**
 * 5편 「이름 없는 변수」
 * Java 25부터는 선언은 해야 하지만 쓰지 않는 변수의 이름을 _ 로 적을 수 있다.
 * 반복 횟수만 세는 for 문과, 예외 객체를 쓰지 않는 catch 절에 썼다.
 */
public class Under2 {

    public static void main(String[] args) {
        int count = 0;
        for (var _ : List.of("a", "b", "c")) count++;
        try {
            Integer.parseInt("x");
        } catch (NumberFormatException _) {
            System.out.println("not a number");
        }
        System.out.println(count);
    }
}
