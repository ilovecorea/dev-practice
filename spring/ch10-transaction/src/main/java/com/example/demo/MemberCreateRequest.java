package com.example.demo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// 6편 "요청 본문 검증": 등록 요청의 본문. @Valid 를 붙여 받으면 어노테이션의 조건을 검사한다.
public record MemberCreateRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@Min(0) int age) {
}
