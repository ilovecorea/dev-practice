package com.example.demo;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// findById() 는 호출될 때마다 로그를 남기고 횟수를 센다. 캐시가 DB 조회를 줄였는지 이 횟수로 확인한다.
// 동시 조회 실습에서 요청이 겹치게 하려고 조회마다 0.2초를 기다린다.
@Repository
public class ProductRepository {

	private static final Logger log = LoggerFactory.getLogger(ProductRepository.class);

	private final JdbcClient jdbc;
	private final AtomicInteger queryCount = new AtomicInteger();

	public ProductRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	public Optional<Product> findById(Long id) {
		log.info("DB 조회 id={}", id);
		queryCount.incrementAndGet();
		sleep();
		return jdbc.sql("select id, name, price from product where id = ?")
			.param(id)
			.query(Product.class)
			.optional();
	}

	private void sleep() {
		try {
			Thread.sleep(200);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	public void updatePrice(Long id, int price) {
		jdbc.sql("update product set price = ? where id = ?").params(price, id).update();
	}

	public int queryCount() {
		return queryCount.get();
	}
}
