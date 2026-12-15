package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 5편 "@Value": app.greeting 값을 출력한다. 값이 어디에도 없으면 콜론 뒤의 기본값을 쓴다.
@Component
public class PrintRunner implements CommandLineRunner {

	private final String greeting;

	public PrintRunner(@Value("${app.greeting:기본 인사}") String greeting) {
		this.greeting = greeting;
	}

	@Override
	public void run(String... args) {
		System.out.println("greeting = " + greeting);
	}
}
