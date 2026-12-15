package com.example.demo.plugin;

// 코드 어디에서도 직접 쓰지 않고, 이름으로만 불러 쓰는 클래스
public class Hello implements Runnable {

	@Override
	public void run() {
		System.out.println("Hello 플러그인 실행");
	}
}
