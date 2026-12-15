package com.example.demo.api;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 모의 결제 API. 같은 멱등 키(Idempotency-Key)로 다시 들어온 요청은 처리하지 않고 처음 결과를 돌려준다.
// 멱등 키가 없으면 재시도마다 결제가 새로 처리된다. GET /admin/payments 로 처리한 결제 목록을 본다.
@RestController
@Profile("api")
public class PaymentApiController {

	private final List<String> processed = new CopyOnWriteArrayList<>();
	private final Map<String, String> results = new ConcurrentHashMap<>();

	@PostMapping("/payments")
	public Map<String, String> pay(@RequestParam long amount, @RequestParam(defaultValue = "0") long delayMs,
			@RequestHeader(name = "Idempotency-Key", required = false) String key) throws InterruptedException {
		Thread.sleep(delayMs);
		if (key != null && results.containsKey(key)) {
			System.out.println("중복 요청 key=" + key);
			return Map.of("paymentId", results.get(key));
		}
		String paymentId = "P" + (processed.size() + 1);
		processed.add(paymentId + ":" + amount);
		if (key != null) {
			results.put(key, paymentId);
		}
		System.out.println("결제 처리 paymentId=" + paymentId + " key=" + key);
		return Map.of("paymentId", paymentId);
	}

	@GetMapping("/admin/payments")
	public List<String> payments() {
		return processed;
	}
}
