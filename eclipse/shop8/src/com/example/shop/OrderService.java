package com.example.shop;

import java.util.List;

/** 주문 금액을 계산한다. */
public class OrderService {

	private final DiscountPolicy policy;

	public OrderService(DiscountPolicy policy) {
		this.policy = policy;
	}

	public int pay(List<Item> items) {
		int amount = 0;
		for (Item item : items) {
			amount += item.getPrice() * item.getQuantity();
		}
		int discount = policy.discount(amount);
		return amount - discount;
	}
}
