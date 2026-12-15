package shop.core;

import shop.common.Money;

public class Cart { // 장바구니. 담은 상품 가격의 합계를 shop-common 의 Money 로 관리한다
    private Money total = new Money(0);

    public void add(Money price) { // 상품 가격을 합계에 더한다
        total = total.plus(price);
    }

    public Money total() { // 공개 메서드가 Money 를 돌려주므로, Cart 를 쓰는 모듈은 shop-common 도 컴파일 클래스패스에 있어야 한다
        return total;
    }
}

// 주석을 줄 끝과 클래스 뒤에 둔 것은 글의 컴파일 오류 출력(Cart.java:[9,22])과 줄 번호를 맞추기 위해서다.
