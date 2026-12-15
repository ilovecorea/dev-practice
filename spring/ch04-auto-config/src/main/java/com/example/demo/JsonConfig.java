package com.example.demo;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.SerializationFeature;

// 4편 "커스터마이저 빈 등록": 자동 구성이 JsonMapper 를 만들 때 들여쓰기 기능을 켠다.
// 같은 결과는 application.properties 의 spring.jackson.serialization.indent-output=true 로도 얻는다.
// JsonMapper 빈을 직접 정의하는 경우는 테스트(DirectJsonMapperTest)에서 확인한다.
@Configuration
public class JsonConfig {

	@Bean
	public JsonMapperBuilderCustomizer indentOutput() {
		return builder -> builder.enable(SerializationFeature.INDENT_OUTPUT);
	}
}
