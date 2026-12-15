package com.example.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

// 5편 "생성자 바인딩"의 클래스. @ConstructorBinding 을 붙이지 않았다.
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
