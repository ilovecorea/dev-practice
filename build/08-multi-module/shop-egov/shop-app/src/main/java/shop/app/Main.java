package shop.app;

import shop.common.Money;
import shop.core.Cart;

public class Main { // 실행 앱. 장바구니에 상품 두 개를 담고 합계를 출력한다
    public static void main(String[] args) {
        Cart cart = new Cart();
        cart.add(new Money(1000));
        cart.add(new Money(2500));
        System.out.println("합계: " + cart.total().won() + "원");
    }
}

// Main 은 shop-core 의 Cart 뿐 아니라 shop-common 의 Money 도 직접 쓴다.
// Gradle 에서 shop-core 가 shop-common 을 implementation 으로 선언하면 이 파일의 3번째 줄과 9번째 줄에서
// 컴파일 오류가 발생한다. 주석을 클래스 뒤에 둔 것은 글의 오류 출력과 줄 번호를 맞추기 위해서다.
