package com.example.autoconfig;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

// greeting.enabled 가 true 이거나 없을 때만 적용되고(클래스 조건),
// 개발자가 GreetingService 빈을 등록하지 않았을 때만 기본 빈을 등록한다(메서드 조건).
// META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports 에 적어야 후보가 된다.
@AutoConfiguration
@ConditionalOnBooleanProperty(name = "greeting.enabled", matchIfMissing = true)
public class GreetingAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	public GreetingService greetingService() {
		return new GreetingService("Hello");
	}
}
