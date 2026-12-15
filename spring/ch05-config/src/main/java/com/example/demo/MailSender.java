package com.example.demo;

// 5편 "프로필별 빈": 프로필에 따라 구현이 바뀌는 메일 발송 기능
@FunctionalInterface
public interface MailSender {
	String send();
}
