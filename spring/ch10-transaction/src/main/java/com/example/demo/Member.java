package com.example.demo;

import java.time.LocalDateTime;

// 9편 "매퍼 인터페이스": 조회 결과의 열 값을 담는 객체. MyBatis 가 기본 생성자로 만들고 setter 로 값을 넣는다.
public class Member {

	private Long id;
	private String name;
	private String email;
	private int age;
	private LocalDateTime createdAt;

	public Member() {
	}

	public Member(String name, String email, int age) {
		this.name = name;
		this.email = email;
		this.age = age;
	}

	// 글에서 "getter, setter 생략" 으로 줄인 부분
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
