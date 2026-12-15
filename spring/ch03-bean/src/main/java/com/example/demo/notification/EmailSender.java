package com.example.demo.notification;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

// 3편 "@Primary와 @Qualifier": 같은 타입의 빈이 둘이므로 @Primary 를 붙여 기본으로 주입되게 한다.
// @Primary 를 빼면 OrderService 를 만들 때 "required a single bean, but 2 were found" 로 시작에 실패한다.
@Component
@Primary
public class EmailSender implements NotificationSender {

	@Override
	public String send(String message) {
		return "email: " + message;
	}
}
