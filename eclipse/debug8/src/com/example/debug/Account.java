package com.example.debug;

/** 잔액과 이자 지급 횟수를 가진 계좌다. */
public class Account {

	private final String id;
	private final long balance;
	private final int payments;

	public Account(String id, long balance, int payments) {
		this.id = id;
		this.balance = balance;
		this.payments = payments;
	}

	public String getId() {
		return id;
	}

	public long getBalance() {
		return balance;
	}

	public int getPayments() {
		return payments;
	}
}
