package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// 4편 "자동 구성 바꾸기": 레코드를 돌려주면 자동 구성된 JsonMapper 가 JSON으로 바꾼다.
@RestController
public class HelloController {

	record Greeting(String message, int count) { }

	@GetMapping("/hello")
	public Greeting hello() {
		return new Greeting("Hello, Spring Boot", 1);
	}
}
