// 3.5 에서 Spring Retry(org.springframework.retry.annotation.Retryable, @EnableRetry)로 쓴 재시도 조각(원고 6편 "버전별 차이").
// maxAttempts = 3 은 첫 호출을 포함한 횟수로, 4.2 의 maxRetries = 2 와 같다. 2.7 에서는 retryFor 대신 value 를 쓴다.

@Retryable(retryFor = { RateServerException.class, ResourceAccessException.class },
		maxAttempts = 3, backoff = @Backoff(delay = 200, multiplier = 2))
public ExchangeRate getRate(String currency, long delayMs) {
	return client.getRate(currency, delayMs);
}
