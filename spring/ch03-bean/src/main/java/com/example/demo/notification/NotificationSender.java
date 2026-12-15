package com.example.demo.notification;

// 알림을 보내는 기능의 인터페이스. 구현 빈이 둘(EmailSender, SmsSender)이다.
public interface NotificationSender {
	String send(String message);
}
