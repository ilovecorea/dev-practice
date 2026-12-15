package com.example.demo.order;

import java.time.Clock;
import java.time.LocalDate;

import com.example.demo.notification.NotificationSender;
import org.springframework.stereotype.Service;

// 3편 "의존성 주입하기": 생성자로 NotificationSender 와 Clock 빈을 받는다.
// SmsSender 를 받으려면 파라미터에 @Qualifier("smsSender") 를 붙인다.
@Service
public class OrderService {

	private final NotificationSender sender;
	private final Clock clock;

	public OrderService(NotificationSender sender, Clock clock) {
		this.sender = sender;
		this.clock = clock;
	}

	public String order(String item) {
		return sender.send(item + " ordered on " + LocalDate.now(clock));
	}
}
