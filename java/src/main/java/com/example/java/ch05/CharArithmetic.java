package com.example.java.ch05;

/**
 * 5편 「기본형 8가지」
 * char 에 정수를 더하면 결과가 int 가 된다. 그래서 'A' + 1 은 문자 B 가 아니라 숫자 66으로 출력된다.
 */
public class CharArithmetic {

    public static void main(String[] args) {
        char c = 'A';
        System.out.println(c + 1);          // 66
        System.out.println((char) (c + 1)); // B
    }
}
