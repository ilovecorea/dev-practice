package com.example.demo;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	// 3편 "빈 목록 확인하기": 전체 빈 개수와 com.example 패키지의 빈, clock 빈을 출력한다.
	@Bean
	CommandLineRunner printBeans(ApplicationContext context) {
		return args -> {
			System.out.println("bean count: " + context.getBeanDefinitionCount());
			Arrays.stream(context.getBeanDefinitionNames())
				.filter(name -> context.getType(name).getName().startsWith("com.example")
						|| name.equals("clock"))
				.forEach(name -> System.out.println(name + " : " + context.getType(name).getSimpleName()));
		};
	}
}
