package com.example.deposit.interest;

import java.math.BigDecimal;

public class MistakeDemo {
    public static void main(String[] args) {
        // 1. 자릿수를 정하지 않고 나누면, 끝나지 않는 소수에서 예외가 발생한다
        try {
            BigDecimal.valueOf(3_500_000).divide(BigDecimal.valueOf(36_500));
        } catch (ArithmeticException ex) {
            System.out.println("1. " + ex.getMessage());
        }

        // 2. equals는 소수 자릿수까지 비교한다
        BigDecimal a = new BigDecimal("2.8");
        BigDecimal b = new BigDecimal("2.800");
        System.out.println("2. equals = " + a.equals(b) + ", compareTo = " + a.compareTo(b));
    }
}
