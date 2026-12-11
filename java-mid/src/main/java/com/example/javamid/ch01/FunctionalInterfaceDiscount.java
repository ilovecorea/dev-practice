package com.example.javamid.ch01;

/**
 * 중급 1편 "@FunctionalInterface" 절.
 * Discount 는 가격을 받아 할인한 가격을 반환하는 함수형 인터페이스다.
 * then 은 할인 두 개를 차례로 적용하는 default 메서드다. default 메서드는 추상 메서드 수에 들어가지 않는다.
 * 추상 메서드를 하나 더 추가했을 때의 컴파일 오류는 errors/ch01/TwoAbstractMethods.java 에 있다.
 */
public class FunctionalInterfaceDiscount {
    @FunctionalInterface
    interface Discount {
        int apply(int price);

        default Discount then(Discount next) {
            return price -> next.apply(apply(price));
        }
    }

    public static void main(String[] args) {
        Discount tenPercent = price -> price * 90 / 100;
        Discount minus1000 = price -> price - 1000;
        System.out.println(tenPercent.apply(20000));
        // 10% 할인한 18000원에서 1000원을 더 뺀다.
        System.out.println(tenPercent.then(minus1000).apply(20000));
    }
}
