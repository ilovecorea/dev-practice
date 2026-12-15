package com.example.debug;

/** 원격 디버깅 실습용으로, 2초마다 숫자를 하나씩 올려 출력한다. */
public class Ticker {

	public static void main(String[] args) throws InterruptedException {
		int count = 0;
		while (true) {
			count = next(count);
			System.out.println("tick " + count);
			Thread.sleep(2000);
		}
	}

	static int next(int count) {
		int result = count + 1;
		return result;
	}
}
