package com.example.demo.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

// 인터페이스에는 @HttpExchange 로 공통 경로를, 메서드에는 @GetExchange 로 HTTP 메서드와 경로를 적는다.
// 구현 클래스는 Spring 이 만든다(RateClientConfig 의 @ImportHttpServices).
@HttpExchange("/rates")
public interface ExchangeRateClient {

	@GetExchange("/{currency}")
	ExchangeRate getRate(@PathVariable String currency, @RequestParam long delayMs);
}
