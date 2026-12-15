package com.example.demo.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 주문을 기본 DB 에 커밋한 뒤 전표를 기록한다. 전표 기록이 실패하면 주문은 그대로 두고 오류 로그를 남긴다.
@RestController
class OrderController {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	private final OrderService orderService;

	private final LedgerService ledgerService;

	OrderController(OrderService orderService, LedgerService ledgerService) {
		this.orderService = orderService;
		this.ledgerService = ledgerService;
	}

	@PostMapping("/orders")
	long place(@RequestParam long productId, @RequestParam int qty, @RequestParam long amount) {
		long orderId = orderService.place(productId, qty, amount);
		try {
			ledgerService.record(orderId, amount);
		}
		catch (RuntimeException e) {
			log.error("회계 전표 기록 실패 orderId={} amount={}", orderId, amount, e);
		}
		return orderId;
	}
}
