package com.example.demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

// 5편 "버전별 차이 - 생성자 바인딩": 3.0부터는 생성자가 하나뿐이면 @ConstructorBinding 없이 생성자로 값을 받는다.
// 2.7.18에서는 같은 클래스가 "required a bean of type 'java.lang.String'" 로 시작에 실패했다.
@ConfigurationProperties("legacy")
public class ClassProperties {

	private final String name;

	public ClassProperties(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}
}
