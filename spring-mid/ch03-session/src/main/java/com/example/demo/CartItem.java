package com.example.demo;

import java.io.Serializable;

// 세션 속성은 Java 직렬화로 Redis 에 저장된다.
// serialVersionUID 를 적어 두면 필드를 추가한 새 버전을 배포해도 기존 세션을 읽을 수 있다.
// 이 줄이 없으면 클래스가 바뀔 때마다 값이 달라져 InvalidClassException 이 발생한다.
public class CartItem implements Serializable {

	private static final long serialVersionUID = 1L;

	private final String name;
	private final int quantity;

	public CartItem(String name, int quantity) {
		this.name = name;
		this.quantity = quantity;
	}

	public String getName() {
		return name;
	}

	public int getQuantity() {
		return quantity;
	}
}
