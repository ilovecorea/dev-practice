package com.example.lib;

// 라이브러리 2.0: 우대율(%)을 받는 메서드를 추가했다.
public class Fee {

    public static long calc(long amount) {
        return amount / 1000;
    }

    public static long calc(long amount, int discountPercent) {
        return calc(amount) * (100 - discountPercent) / 100;
    }
}
