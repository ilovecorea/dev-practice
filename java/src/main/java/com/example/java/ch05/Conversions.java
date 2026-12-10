package com.example.java.ch05;

/**
 * 5편 「형 변환과 연산 결과」
 * 정수 오버플로와 정수 나눗셈의 소수점 버림은 오류로 처리되지 않는다. 결과는 Java 8부터 25까지 같다.
 */
public class Conversions {

    public static void main(String[] args) {
        int max = Integer.MAX_VALUE;
        System.out.println(max + 1);         // -2147483648 (오버플로)
        System.out.println(7 / 2);           // 3 (정수끼리 나누면 소수점 아래를 버린다)
        System.out.println(7 / 2.0);         // 3.5
        System.out.println(0.1 + 0.2);       // 0.30000000000000004 (이진 부동소수점의 오차)
        System.out.println((int) 3.99);      // 3 (반올림하지 않고 버린다)
        System.out.println((byte) 200);      // -56 (아래 8비트만 남는다)
    }
}
