package com.example.demo.web;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

// 주문 앱과 재고 앱이 같은 컨트롤러를 쓴다. 주문 앱은 /orders, 재고 앱은 /stock 을 처리한다.
@RestController
class OrderController {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	private final RestClient restClient;

	private final ObservationRegistry observationRegistry;

	private final Counter orderCounter;

	// RestClient.Builder 빈으로 만든 클라이언트는 요청에 추적 헤더(traceparent)를 넣는다.
	OrderController(RestClient.Builder builder, @Value("${inventory.url}") String inventoryUrl,
			ObservationRegistry observationRegistry, MeterRegistry meterRegistry) {
		this.restClient = builder.baseUrl(inventoryUrl).build();
		this.observationRegistry = observationRegistry;
		// 직접 만든 지표: 주문 접수 건수
		this.orderCounter = Counter.builder("orders.placed").description("주문 접수 건수").register(meterRegistry);
	}

	@GetMapping("/orders/{id}")
	String order(@PathVariable long id) {
		log.info("주문 {} 접수", id);
		String stock = this.restClient.get().uri("/stock/{id}", id).retrieve().body(String.class);
		// Observation 하나로 지표(order.price)와 스팬을 함께 만든다.
		String result = Observation.createNotStarted("order.price", this.observationRegistry)
			.lowCardinalityKeyValue("grade", id % 2 == 0 ? "vip" : "normal")
			.observe(() -> price(id));
		this.orderCounter.increment();
		return "order " + id + ", " + stock + ", " + result;
	}

	@GetMapping("/stock/{id}")
	String stock(@PathVariable long id) throws InterruptedException {
		log.info("재고 {} 조회", id);
		Thread.sleep(30);
		return "stock 7";
	}

	private String price(long id) {
		try {
			Thread.sleep(50);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
		return "price " + (id * 1000);
	}
}
