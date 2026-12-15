package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// SpringApplication.exit() 는 작업 상태를 종료 코드로 바꾼다(COMPLETED 0, FAILED 5).
// System.exit 로 그 값을 넘겨야 스케줄러가 종료 코드로 실패를 알 수 있다.
@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		System.exit(SpringApplication.exit(SpringApplication.run(DemoApplication.class, args)));
	}

}
