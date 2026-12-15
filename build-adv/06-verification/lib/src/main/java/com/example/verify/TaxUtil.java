package com.example.verify;

/**
 * 이자에 붙는 세금을 계산하는 실습 라이브러리.
 */
public class TaxUtil {
    /**
     * 이자에 15.4%를 곱한 세금을 원 단위로 돌려준다.
     * 실습에서는 이 줄의 154 를 100 으로 바꾼 JAR 로 저장소의 파일을 교체해 변조를 흉내 낸다.
     */
    public static long tax(long interest) {
        return interest * 154 / 1000;
    }
}
