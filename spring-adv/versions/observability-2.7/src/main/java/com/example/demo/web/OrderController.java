package com.example.demo.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

// 2.7 에는 RestClient 와 Observation API 가 없다. RestTemplate 으로 재고 앱을 호출하고, order.price 는 뺐다.
@RestController
class OrderController {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	private final RestTemplate restTemplate;

	// RestTemplateBuilder 빈으로 만든 RestTemplate 은 Sleuth 가 요청에 B3 추적 헤더를 넣는다.
	OrderController(RestTemplateBuilder builder, @Value("${inventory.url}") String inventoryUrl) {
		this.restTemplate = builder.rootUri(inventoryUrl).build();
	}

	@GetMapping("/orders/{id}")
	String order(@PathVariable long id) {
		log.info("주문 {} 접수", id);
		String stock = this.restTemplate.getForObject("/stock/{id}", String.class, id);
		return "order " + id + ", " + stock;
	}

	@GetMapping("/stock/{id}")
	String stock(@PathVariable long id) throws InterruptedException {
		log.info("재고 {} 조회", id);
		Thread.sleep(30);
		return "stock 7";
	}

}
