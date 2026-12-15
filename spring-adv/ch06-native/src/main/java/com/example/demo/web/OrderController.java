package com.example.demo.web;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

	private final JdbcTemplate jdbcTemplate;

	OrderController(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// 쿼리 하나가 ms 밀리초 걸리는 주문 조회
	@GetMapping("/orders")
	String orders(@RequestParam(defaultValue = "50") int ms) {
		this.jdbcTemplate.queryForObject("select pg_sleep(?)", Object.class, ms / 1000.0);
		return "ok";
	}
}
