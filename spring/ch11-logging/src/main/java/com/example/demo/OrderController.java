package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	@GetMapping("/orders/{id}")
	public String find(@PathVariable long id) {
		log.debug("주문 조회 시작: id={}", id);
		if (id <= 0) {
			log.warn("잘못된 주문 번호: id={}", id);
			return "invalid";
		}
		log.info("주문 조회 완료: id={}", id);
		return "order-" + id;
	}

	@GetMapping("/orders/{id}/fail")
	public String fail(@PathVariable long id) {
		try {
			throw new IllegalStateException("재고 시스템 응답 없음");
		}
		catch (IllegalStateException ex) {
			log.error("주문 처리 실패: id={}", id, ex);
			return "fail";
		}
	}
}

// 11편 "기본 로그 형식": 정상 조회는 INFO, 잘못된 번호는 WARN, 예외는 ERROR 와 스택 트레이스로 남긴다.
// 주문 조회 시작은 DEBUG 라서, 로그 수준을 debug 로 낮춰야 출력된다.
// 글의 스택 트레이스(OrderController.java:28)와 줄 번호를 맞추려고 설명 주석을 파일 끝에 두었다.
