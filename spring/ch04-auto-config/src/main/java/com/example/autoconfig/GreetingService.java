package com.example.autoconfig;

// 4편 "자동 구성 만들기": 공통 모듈이 기본으로 제공하는 빈.
// 자동 구성 클래스는 컴포넌트 스캔 대상이 되면 안 되므로, 시작 클래스(com.example.demo) 밖의 패키지에 둔다.
public class GreetingService {

	private final String prefix;

	public GreetingService(String prefix) {
		this.prefix = prefix;
	}

	public String greet(String name) {
		return prefix + ", " + name;
	}
}
