package com.example.demo.client;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

// /direct/{currency} 는 RestClient 로 직접 호출하고, /quotes/{currency} 는 HTTP 인터페이스(ExchangeRateClient)로 호출한다.
@RestController
@Profile("client")
public class RateController {

	private final ExchangeRateClient rateClient;
	private final RestClient restClient;

	// RestClient.Builder 빈은 spring-boot-starter-restclient 가 있어야 등록된다(Spring Boot 4.0 부터).
	public RateController(ExchangeRateClient rateClient, RestClient.Builder builder) {
		this.rateClient = rateClient;
		this.restClient = builder.baseUrl("http://localhost:18090").build();
	}

	@GetMapping("/direct/{currency}")
	public ExchangeRate direct(@PathVariable String currency, @RequestParam(defaultValue = "0") long delayMs) {
		return restClient.get()
			.uri("/rates/{currency}?delayMs={delayMs}", currency, delayMs)
			.retrieve()
			.body(ExchangeRate.class);
	}

	@GetMapping("/quotes/{currency}")
	public ExchangeRate quote(@PathVariable String currency, @RequestParam(defaultValue = "0") long delayMs) {
		return rateClient.getRate(currency, delayMs);
	}

	// 외부 API 의 4xx, 5xx 응답은 502(Bad Gateway)로 바꿔 돌려준다.
	@ExceptionHandler(RateApiException.class)
	public ResponseEntity<Map<String, Object>> rateApiError(RateApiException ex) {
		return ResponseEntity.status(502).body(Map.of("error", ex.getMessage()));
	}

	// 응답 대기 시간을 넘기면 504(Gateway Timeout)로 돌려준다.
	@ExceptionHandler(ResourceAccessException.class)
	public ResponseEntity<Map<String, Object>> timeout(ResourceAccessException ex) {
		return ResponseEntity.status(504).body(Map.of("error", ex.getClass().getSimpleName() + ": " + ex.getMessage()));
	}
}
