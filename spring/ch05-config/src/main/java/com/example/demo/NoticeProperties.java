package com.example.demo;

import java.time.Duration;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

// 5편 "@ConfigurationProperties"와 "설정값 검증": notice 로 시작하는 설정값을 레코드 하나로 받는다.
// sender 가 비어 있으면 애플리케이션이 시작되지 않는다.
@ConfigurationProperties("notice")
@Validated
public record NoticeProperties(
		@NotBlank String sender,
		@DefaultValue("30s") Duration timeout,
		List<String> receivers) {
}
