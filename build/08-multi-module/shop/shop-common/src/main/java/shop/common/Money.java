package shop.common;

public record Money(long won) { // 금액(원)을 담는 값 객체. 다른 모듈(shop-core, shop-app)이 함께 쓰는 공통 타입이다
    public Money plus(Money other) { // 두 금액을 더한 새 Money 를 돌려준다. 원래 객체는 바뀌지 않는다
        return new Money(won + other.won);
    }
}
