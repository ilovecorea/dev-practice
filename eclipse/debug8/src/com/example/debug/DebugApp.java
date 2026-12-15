package com.example.debug;

import java.util.Arrays;
import java.util.List;

public class DebugApp {

	public static void main(String[] args) {
		List<Account> accounts = Arrays.asList(
				new Account("A-001", 1000000, 12),
				new Account("A-002", 2500000, 4),
				new Account("A-003", 800000, 0),
				new Account("A-004", 300000, 1));

		InterestCalculator calculator = new InterestCalculator(3);
		for (int i = 0; i < accounts.size(); i++) {
			Account account = accounts.get(i);
			long interest = calculator.interestPerPayment(account);
			System.out.println(account.getId() + " = " + interest);
		}
	}
}
