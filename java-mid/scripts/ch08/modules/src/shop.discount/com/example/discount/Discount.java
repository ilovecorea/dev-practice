package com.example.discount;

import com.example.discount.internal.Rate;

/** 등급별 할인율을 적용한 가격을 계산한다. 다른 모듈에 공개하는 클래스다. */
public class Discount {
    public static int apply(int price, String grade) {
        return price - price * Rate.of(grade) / 100;
    }
}
