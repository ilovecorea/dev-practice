package com.example.app;

import com.example.discount.internal.Rate;

// 중급 8편 "공개하지 않은 패키지 사용" 절: 공개하지 않은 패키지의 Rate 를 직접 가져오면 컴파일 오류가 발생한다.
public class Main {
    public static void main(String[] args) {
        System.out.println(Rate.of("VIP"));
    }
}
