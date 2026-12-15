package com.example.demo.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;

// 주소마다 RateService 와 PaymentService 의 메서드를 하나씩 호출하고, 예외를 상태 코드로 바꾼다.
// 4xx, 5xx 는 502, 응답 대기 시간 초과는 504, 동시 호출 거절(InvocationRejectedException)은 503 이다.
@RestController
@Profile("client")
public class RateController {

	private final RateService rateService;
	private final PaymentService paymentService;

	public RateController(RateService rateService, PaymentService paymentService) {
		this.rateService = rateService;
		this.paymentService = paymentService;
	}

	@PostMapping("/pay")
	public Map<String, String> pay(@RequestParam long amount, @RequestParam(defaultValue = "0") long delayMs,
			@RequestParam(defaultValue = "false") boolean useKey) {
		String key = useKey ? UUID.randomUUID().toString() : null;
		return paymentService.pay(amount, delayMs, key);
	}

	@GetMapping("/quotes/{currency}")
	public ExchangeRate quote(@PathVariable String currency, @RequestParam(defaultValue = "0") long delayMs) {
		return rateService.getRate(currency, delayMs);
	}

	@GetMapping("/budget/{currency}")
	public ExchangeRate budget(@PathVariable String currency, @RequestParam(defaultValue = "0") long delayMs) {
		return rateService.getRateWithBudget(currency, delayMs);
	}

	@GetMapping("/limited/{currency}")
	public ExchangeRate limited(@PathVariable String currency, @RequestParam(defaultValue = "0") long delayMs) {
		return rateService.getRateLimited(currency, delayMs);
	}

	@GetMapping("/rejecting/{currency}")
	public ExchangeRate rejecting(@PathVariable String currency, @RequestParam(defaultValue = "0") long delayMs) {
		return rateService.getRateRejecting(currency, delayMs);
	}

	@ExceptionHandler(RateApiException.class)
	public ResponseEntity<Map<String, Object>> rateApiError(RateApiException ex) {
		return ResponseEntity.status(502).body(Map.of("error", ex.getMessage()));
	}

	@ExceptionHandler(ResourceAccessException.class)
	public ResponseEntity<Map<String, Object>> timeout(ResourceAccessException ex) {
		return ResponseEntity.status(504).body(Map.of("error", ex.getClass().getSimpleName()));
	}

	@ExceptionHandler(RejectedExecutionException.class)
	public ResponseEntity<Map<String, Object>> rejected(RejectedExecutionException ex) {
		return ResponseEntity.status(503).body(Map.of("error", ex.getClass().getSimpleName() + ": " + ex.getMessage()));
	}
}
