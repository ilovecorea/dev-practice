package com.example.demo.notification;

import org.springframework.stereotype.Component;

// 3편 "주입할 빈 지정": EmailSender 와 같은 구조로, 메시지 앞에 "sms: " 를 붙인다.
@Component
public class SmsSender implements NotificationSender {

	@Override
	public String send(String message) {
		return "sms: " + message;
	}
}
