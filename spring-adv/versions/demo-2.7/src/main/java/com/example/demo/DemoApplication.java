package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	// 요청을 처리한 스레드를 돌려준다.
	// 3.5 는 --spring.threads.virtual.enabled=true 이면 VirtualThread[...] 를, 2.7 은 설정을 무시하고 Thread[...] 를 돌려준다.
	@GetMapping("/thread")
	String thread() {
		return Thread.currentThread().toString();
	}

}
