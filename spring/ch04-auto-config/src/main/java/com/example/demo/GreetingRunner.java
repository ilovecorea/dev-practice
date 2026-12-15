package com.example.demo;

import com.example.autoconfig.GreetingService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 4편 "자동 구성 만들기": GreetingService 를 주입받아 greet("Spring") 을 출력한다.
// greeting.enabled=false 로 실행하면 빈이 없으므로 "빈 없음" 을 출력한다.
@Component
public class GreetingRunner implements CommandLineRunner {

	private final ObjectProvider<GreetingService> greetingService;

	public GreetingRunner(ObjectProvider<GreetingService> greetingService) {
		this.greetingService = greetingService;
	}

	@Override
	public void run(String... args) {
		GreetingService service = greetingService.getIfAvailable();
		System.out.println(service == null ? "빈 없음" : service.greet("Spring"));
	}
}
