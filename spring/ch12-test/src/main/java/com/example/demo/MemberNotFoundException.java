package com.example.demo;

// 7편: 업무 예외. 처리기가 없으면 Spring Boot의 기본 오류 응답(500)이 된다.
public class MemberNotFoundException extends RuntimeException {

	private final Long id;

	public MemberNotFoundException(Long id) {
		super("회원을 찾을 수 없습니다. id=" + id);
		this.id = id;
	}

	public Long getId() {
		return id;
	}
}
