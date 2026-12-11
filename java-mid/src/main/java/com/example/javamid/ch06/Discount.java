package com.example.javamid.ch06;

/**
 * 중급 6편 "테스트 작성과 실행" 절의 테스트 대상 클래스.
 * 회원 등급에 따라 할인된 가격을 계산한다. VIP 는 20%, GOLD 는 10%를 할인하고, 가격이 음수이면 예외를 던진다.
 *
 * 이 파일은 "테스트로 찾은 오버플로" 절에서 고친 코드다. 곱셈 전에 가격을 long 으로 바꿔 오버플로를 막는다.
 * 글에서 처음 만든 코드(price * 80 / 100)는 1억 원에서 결과가 음수가 된다. 고치기 전 코드는 scripts/ch06 에 있다.
 */
public class Discount {
    public static int apply(int price, String grade) {
        if (price < 0) {
            throw new IllegalArgumentException("price must not be negative: " + price);
        }
        switch (grade) {
            case "VIP": return (int) ((long) price * 80 / 100);
            case "GOLD": return (int) ((long) price * 90 / 100);
            default: return price;
        }
    }
}
