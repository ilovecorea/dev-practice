package com.example.demo.async;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 요청마다 MDC 에 요청 ID 를 넣고, mode 값(send, fail, self)에 따라 메일 서비스의 메서드를 고른다.
// /points 는 @Async 메서드 두 개를 동시에 시작해 결과를 모으고, /bulk 는 메일 발송을 count 건 제출한다.
@RestController
public class OrderController {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	private final MailService mailService;

	public OrderController(MailService mailService) {
		this.mailService = mailService;
	}

	@PostMapping("/orders/{orderId}")
	public Map<String, String> order(@PathVariable String orderId, @RequestParam(defaultValue = "send") String mode) {
		MDC.put("requestId", UUID.randomUUID().toString().substring(0, 8));
		try {
			log.info("주문 저장 orderId={}", orderId);
			switch (mode) {
				case "send" -> mailService.send(orderId);
				case "fail" -> mailService.sendFail(orderId);
				case "self" -> mailService.sendAll(orderId);
				default -> throw new IllegalArgumentException(mode);
			}
			log.info("주문 응답 orderId={}", orderId);
			return Map.of("orderId", orderId, "status", "ORDERED");
		}
		finally {
			MDC.clear();
		}
	}

	@PostMapping("/points")
	public Map<String, String> points() {
		long start = System.currentTimeMillis();
		CompletableFuture<String> a = mailService.lookupPoint("C1");
		CompletableFuture<String> b = mailService.lookupPoint("C2");
		String result = a.join() + "," + b.join();
		log.info("포인트 조회 완료 {}ms", System.currentTimeMillis() - start);
		return Map.of("points", result);
	}

	@PostMapping("/bulk")
	public Map<String, Integer> bulk(@RequestParam int count) {
		for (int i = 1; i <= count; i++) {
			mailService.send("B" + i);
		}
		return Map.of("submitted", count);
	}
}
