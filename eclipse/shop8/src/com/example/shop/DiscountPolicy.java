package com.example.shop;

/** 주문 금액에서 깎아 줄 금액을 계산한다. */
public interface DiscountPolicy {

	int discount(int amount);
}
