package com.example.shop;

/** 주문 금액의 일정 비율을 할인한다. */
public class RateDiscount implements DiscountPolicy {

	private final int percent;

	public RateDiscount(int percent) {
		this.percent = percent;
	}

	@Override
	public int discount(int amount) {
		return amount * percent / 100;
	}
}
