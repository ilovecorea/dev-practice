package com.example.java.ch05;

/**
 * 5편 「== 비교와 캐시」
 * 래퍼 객체를 == 로 비교하면 값이 아니라 같은 객체인지를 비교한다.
 * -128부터 127까지는 박싱할 때 같은 객체가 나오므로 true 이고, 128은 false 다. 값 비교에는 equals 를 쓴다.
 */
public class WrapperCache {

    public static void main(String[] args) {
        Integer a = 127, b = 127, c = 128, d = 128;
        System.out.println(a == b);      // true
        System.out.println(c == d);      // false
        System.out.println(c.equals(d)); // true
    }
}
