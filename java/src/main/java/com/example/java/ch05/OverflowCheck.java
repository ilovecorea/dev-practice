package com.example.java.ch05;

/**
 * 5편 「오버플로 검사」
 * Math.addExact 는 결과가 int 범위를 넘으면 ArithmeticException 을 던진다.
 */
public class OverflowCheck {

    public static void main(String[] args) {
        try {
            Math.addExact(Integer.MAX_VALUE, 1);
        } catch (ArithmeticException e) {
            System.out.println(e.getMessage()); // integer overflow
        }
    }
}
