package com.example.demo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

// 8편 "엔티티 클래스": member 테이블의 행 하나에 대응한다.
// @GeneratedValue 만 붙인 id 는 member_seq 시퀀스에서 번호를 50개씩 미리 받아 쓴다.
@Entity
public class Member {

	@Id
	@GeneratedValue
	private Long id;

	@Column(nullable = false, length = 50)
	private String name;

	@Column(nullable = false, unique = true)
	private String email;

	private int age;

	// JPA 가 객체를 만들 때 쓰는 기본 생성자
	protected Member() {
	}

	public Member(String name, String email, int age) {
		this.name = name;
		this.email = email;
		this.age = age;
	}

	// 글에서 "getter 생략" 으로 줄인 부분
	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public int getAge() {
		return age;
	}
}
