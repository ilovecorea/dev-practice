package com.example.demo.order;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 주문 저장과 재고 차감만 기본 DB 트랜잭션으로 처리한다. 원고 "한쪽 DB만 롤백되는 현상" 절의 첫 버전은
// 이 메서드 안에서 회계 전표도 기록했고, 재고가 부족해 롤백되어도 전표가 회계 DB 에 남았다(테스트의 BrokenOrderService).
@Service
public class OrderService {

	private final JdbcClient jdbcClient;

	public OrderService(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	@Transactional
	public long place(long productId, int qty, long amount) {
		long orderId = jdbcClient.sql("insert into purchase_order (product_id, qty, amount) values (?, ?, ?) returning id")
			.params(productId, qty, amount)
			.query(Long.class)
			.single();
		jdbcClient.sql("update stock set qty = qty - ? where product_id = ?")
			.params(qty, productId)
			.update();
		return orderId;
	}
}
