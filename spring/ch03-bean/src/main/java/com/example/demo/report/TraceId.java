package com.example.demo.report;

import java.util.UUID;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

// 3편 "싱글톤과 프로토타입": 꺼낼 때마다 새 객체가 만들어지는 프로토타입 빈이다.
@Component
@Scope("prototype")
public class TraceId {

	private final String value = UUID.randomUUID().toString().substring(0, 8);

	public String value() {
		return value;
	}
}
