package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// 2편 "애플리케이션 실행하기": GET /hello 에 문자열을 돌려준다.
@RestController
public class HelloController {

	@GetMapping("/hello")
	public String hello() {
		return "Hello, Spring Boot";
	}

}
