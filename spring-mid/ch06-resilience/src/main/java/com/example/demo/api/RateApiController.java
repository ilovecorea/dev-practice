package com.example.demo.api;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 모의 환율 API. POST /admin/fail?times=N 을 받으면 그 뒤의 N번 요청에 503 을 돌려준다.
// 요청마다 호출 순번과 동시에 처리 중인 요청 수를 출력해, 재시도 횟수와 동시 호출 수를 로그로 확인한다.
@RestController
@Profile("api")
public class RateApiController {

	private final AtomicInteger calls = new AtomicInteger();
	private final AtomicInteger active = new AtomicInteger();
	private volatile int failUntil;

	@PostMapping("/admin/fail")
	public Map<String, Integer> fail(@RequestParam int times) {
		calls.set(0);
		failUntil = times;
		return Map.of("failUntil", times);
	}

	@GetMapping("/rates/{currency}")
	public ResponseEntity<?> rate(@PathVariable String currency,
			@RequestParam(defaultValue = "0") long delayMs) throws InterruptedException {
		int call = calls.incrementAndGet();
		int now = active.incrementAndGet();
		try {
			System.out.println("요청 수신 call=" + call + " 동시 처리=" + now);
			Thread.sleep(delayMs);
			if (currency.equals("KRW")) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("code", "E404"));
			}
			if (call <= failUntil) {
				return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("code", "E503"));
			}
			return ResponseEntity.ok(Map.of("currency", currency, "rate", new BigDecimal("1385.50"), "baseDate", "2026-12-14"));
		}
		finally {
			active.decrementAndGet();
		}
	}
}
