package com.example.demo.api;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 모의 환율 API. 통화 코드에 따라 정상 응답, 404(지원하지 않는 통화), 500(ERR)을 돌려주고 delayMs 만큼 늦게 응답한다.
// 실제 외부 API 로는 지연과 오류를 마음대로 만들 수 없으므로 api 프로필로 따로 띄운다.
@RestController
@Profile("api")
public class RateApiController {

	private static final Map<String, BigDecimal> RATES = Map.of(
			"USD", new BigDecimal("1385.50"),
			"JPY", new BigDecimal("9.12"));

	@GetMapping("/rates/{currency}")
	public ResponseEntity<?> rate(@PathVariable String currency,
			@RequestParam(defaultValue = "0") long delayMs,
			@RequestHeader(name = "X-Request-Id", required = false) String requestId) throws InterruptedException {
		Thread.sleep(delayMs);
		System.out.println("요청 수신 currency=" + currency + " requestId=" + requestId);
		if (currency.equals("ERR")) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("code", "E500", "message", "내부 오류"));
		}
		BigDecimal rate = RATES.get(currency);
		if (rate == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("code", "E404", "message", "지원하지 않는 통화"));
		}
		return ResponseEntity.ok(Map.of("currency", currency, "rate", rate, "baseDate", "2026-12-14"));
	}
}
