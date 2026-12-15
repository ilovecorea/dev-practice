package com.example.deposit.interest;

import java.math.BigDecimal;

public class DoubleDemo {
    public static void main(String[] args) {
        // 1. 이진 실수는 0.1을 정확히 저장하지 못한다
        System.out.println("1. 0.1 + 0.2 = " + (0.1 + 0.2));

        // 2. 원금 1,000,000원에 연 2.01%를 적용한 1년 이자는 정확히 20,100원이다
        double d = 1_000_000 * 2.01 / 100;
        System.out.println("2. double 이자 = " + d + ", 원 미만 버림 = " + (long) d);

        // 3. double 값으로 BigDecimal을 만들면 오차까지 그대로 옮겨진다
        System.out.println("3. new BigDecimal(0.1)    = " + new BigDecimal(0.1));
        System.out.println("   BigDecimal.valueOf(0.1) = " + BigDecimal.valueOf(0.1));
        System.out.println("   new BigDecimal(\"0.1\")   = " + new BigDecimal("0.1"));
    }
}
