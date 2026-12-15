package com.example.demo;

// 10편 "체크 예외와 롤백 규칙": 체크 예외는 기본 설정으로는 롤백하지 않는다.
public class AuditException extends Exception {

	public AuditException(String message) {
		super(message);
	}
}
