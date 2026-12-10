package com.example.java.ch05;

/**
 * 5편 「참조형과 null」
 * 배열은 참조형이다. x 를 y 에 대입하면 두 변수가 같은 배열을 가리키므로, y[0] 을 바꾸면 x[0] 도 바뀐다.
 */
public class ReferenceCopy {

    public static void main(String[] args) {
        int[] x = {1, 2, 3};
        int[] y = x;
        y[0] = 99;
        System.out.println(x[0]); // 99
    }
}
