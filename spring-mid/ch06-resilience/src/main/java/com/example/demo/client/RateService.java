package com.example.demo.client;

import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

// maxRetries 는 첫 호출을 뺀 재시도 횟수다. maxRetries = 2 이면 메서드는 최대 세 번 호출된다.
// timeout 은 첫 호출과 재시도, 간격을 합친 전체 시간의 상한이고 진행 중인 호출을 끊지는 않는다.
// @ConcurrencyLimit 은 한 메서드를 동시에 실행하는 스레드 수를 제한한다(기본 BLOCK 은 기다리게, REJECT 는 바로 거절).
@Service
@Profile("client")
public class RateService {

	private final ExchangeRateClient client;

	public RateService(ExchangeRateClient client) {
		this.client = client;
	}

	@Retryable(includes = { RateServerException.class, ResourceAccessException.class },
			maxRetries = 2, delayString = "${rate.retry.delay:200ms}", multiplier = 2)
	public ExchangeRate getRate(String currency, long delayMs) {
		return client.getRate(currency, delayMs);
	}

	@Retryable(includes = { RateServerException.class, ResourceAccessException.class },
			maxRetries = 2, delay = 200, multiplier = 2, timeout = 1500)
	public ExchangeRate getRateWithBudget(String currency, long delayMs) {
		return client.getRate(currency, delayMs);
	}

	@ConcurrencyLimit(2)
	public ExchangeRate getRateLimited(String currency, long delayMs) {
		return client.getRate(currency, delayMs);
	}

	@ConcurrencyLimit(limit = 2, policy = ConcurrencyLimit.ThrottlePolicy.REJECT)
	public ExchangeRate getRateRejecting(String currency, long delayMs) {
		return client.getRate(currency, delayMs);
	}
}
