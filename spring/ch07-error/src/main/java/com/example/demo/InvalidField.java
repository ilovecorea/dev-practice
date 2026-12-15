package com.example.demo;

// 7편 "검증 오류 목록 추가": ProblemDetail 의 errors 확장 필드에 넣는 필드별 오류
public record InvalidField(String name, String message) {
}
