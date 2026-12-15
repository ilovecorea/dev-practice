package com.example.demo.client;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

// 응답 대기 시간 초과(ResourceAccessException)에 두 번 재시도한다.
// 결제처럼 서버에서 이미 처리했을 수 있는 요청을 재시도하면 중복 처리가 생기므로, 멱등 키를 함께 보낸다.
@Service
@Profile("client")
public class PaymentService {

	private final PaymentClient client;

	public PaymentService(PaymentClient client) {
		this.client = client;
	}

	@Retryable(includes = ResourceAccessException.class, maxRetries = 2, delay = 200)
	public Map<String, String> pay(long amount, long delayMs, String idempotencyKey) {
		return client.pay(amount, delayMs, idempotencyKey);
	}
}
