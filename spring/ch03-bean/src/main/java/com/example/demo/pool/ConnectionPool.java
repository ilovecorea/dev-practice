package com.example.demo.pool;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

// 3편 "초기화와 종료 콜백": 생성자, @PostConstruct, @PreDestroy 가 불리는 순서를 출력한다.
@Component
public class ConnectionPool {

	public ConnectionPool() {
		System.out.println("1. constructor");
	}

	@PostConstruct
	void open() {
		System.out.println("2. @PostConstruct: open connections");
	}

	@PreDestroy
	void close() {
		System.out.println("3. @PreDestroy: close connections");
	}
}
