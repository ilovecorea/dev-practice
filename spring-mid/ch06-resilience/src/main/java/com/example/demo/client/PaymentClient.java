package com.example.demo.client;

import java.util.Map;

import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.PostExchange;

// 결제 API 를 부르는 HTTP 인터페이스. 멱등 키는 Idempotency-Key 헤더로 보낸다(값이 null 이면 헤더를 빼고 보낸다).
public interface PaymentClient {

	@PostExchange("/payments")
	Map<String, String> pay(@RequestParam long amount, @RequestParam long delayMs,
			@RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey);
}
