package com.example.debug;

/** 연 이자를 지급 횟수로 나눠 한 번에 줄 이자를 계산한다. */
public class InterestCalculator {

	private final int ratePercent;

	public InterestCalculator(int ratePercent) {
		this.ratePercent = ratePercent;
	}

	public long interestPerPayment(Account account) {
		long yearly = account.getBalance() * ratePercent / 100;
		long each = yearly / account.getPayments();
		return each;
	}
}
