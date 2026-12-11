package com.example.javamid.ch06;

/**
 * 중급 6편 "테스트로 찾은 오버플로" 절.
 * largePrice 테스트가 실패한 원인을 숫자로 확인한다. 1억 원에 80을 곱한 80억은 int 의 최댓값보다 커서
 * 곱셈 결과가 음수로 바뀐다. 곱셈 전에 long 으로 바꾸면 8천만 원이 나온다.
 * 글에는 테스트 결과(expected: <80000000> but was: <-5899345>)만 있고, 이 예제는 그 값을 직접 계산해 본 것이다.
 */
public class Overflow {
    public static void main(String[] args) {
        int price = 100_000_000;
        System.out.println("int 곱셈: " + (price * 80 / 100));
        System.out.println("long 곱셈: " + (int) ((long) price * 80 / 100));
        System.out.println("고친 Discount: " + Discount.apply(price, "VIP"));
    }
}
