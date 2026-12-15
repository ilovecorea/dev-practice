package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// 6편 "API 버전 관리"(Spring Framework 7.0): 같은 URL을 요청의 버전에 따라 다른 메서드가 처리한다.
// 버전은 application.properties 의 설정대로 X-API-Version 헤더에서 읽는다.
@RestController
public class GreetingController {

	@GetMapping(path = "/greeting", version = "1.0")
	public String greetingV1() {
		return "안녕하세요";
	}

	@GetMapping(path = "/greeting", version = "2.0")
	public String greetingV2() {
		return "안녕하세요, 2.0 응답입니다";
	}
}
