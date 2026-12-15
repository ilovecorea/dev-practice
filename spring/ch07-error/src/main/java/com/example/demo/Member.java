package com.example.demo;

// 6편 "요청 값 받기": 응답으로 돌려주는 회원
public record Member(Long id, String name, String email, int age) {
}
