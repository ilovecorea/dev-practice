package com.example.shop;

import java.util.Arrays;
import java.util.List;

public class ShopApp {

	public static void main(String[] args) {
		List<Item> items = Arrays.asList(new Item("keyboard", 30000, 1), new Item("mouse", 10000, 2));

		OrderService normal = new OrderService(new NoDiscount());
		OrderService sale = new OrderService(new RateDiscount(10));

		System.out.println("normal = " + normal.pay(items));
		System.out.println("sale = " + sale.pay(items));
	}
}
