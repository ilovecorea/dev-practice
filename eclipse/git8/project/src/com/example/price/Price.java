package com.example.price;

/** 정가에 할인율을 적용한 판매가를 계산한다. */
public class Price {

	/** 할인율(%)이다. */
	static int discountPercent() {
		return 10;
	}

	static int salePrice(int listPrice) {
		return listPrice - listPrice * discountPercent() / 100;
	}

	public static void main(String[] args) {
		System.out.println("sale = " + salePrice(20000));
	}
}
