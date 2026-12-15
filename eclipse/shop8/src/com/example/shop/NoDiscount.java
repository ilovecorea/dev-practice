package com.example.shop;

/** 할인하지 않는다. */
public class NoDiscount implements DiscountPolicy {

	@Override
	public int discount(int amount) {
		return 0;
	}
}
