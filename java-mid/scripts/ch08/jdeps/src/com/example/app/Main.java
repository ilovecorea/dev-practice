package com.example.app;

import java.util.logging.Logger;

/** 중급 8편 "jdeps로 필요한 모듈 찾기" 절. 할인 가격을 java.util.logging 으로 기록하는 일반 JAR용 클래스다. */
public class Main {
    private static final Logger log = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        int price = 10_000 - 10_000 * 10 / 100;
        log.info("VIP 10000원 -> " + price + "원");
    }
}
