package com.example.demo.notification;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

// 3편 "여러 빈을 모두 주입받기": 같은 타입의 빈을 List 와 Map(빈 이름이 키)으로 모두 받는다.
@Component
public class Senders {

	public Senders(List<NotificationSender> list, Map<String, NotificationSender> map) {
		System.out.println("list: " + list.size() + ", map keys: " + map.keySet());
	}
}
