package com.example.shop;

/** 주문에 담는 상품 한 줄이다. */
public class Item {

	private final String name;
	private final int price;
	private final int quantity;

	public Item(String name, int price, int quantity) {
		this.name = name;
		this.price = price;
		this.quantity = quantity;
	}

	public String getName() {
		return name;
	}

	public int getPrice() {
		return price;
	}

	public int getQuantity() {
		return quantity;
	}
}
