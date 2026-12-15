package com.example.demo.order;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 회계 DB 의 트랜잭션 관리자(ledgerTransactionManager)로 트랜잭션을 열어 전표를 기록한다.
@Service
public class LedgerService {

	private final JdbcClient ledgerJdbcClient;

	public LedgerService(@Qualifier("ledger") JdbcClient ledgerJdbcClient) {
		this.ledgerJdbcClient = ledgerJdbcClient;
	}

	@Transactional("ledgerTransactionManager")
	public void record(long orderId, long amount) {
		ledgerJdbcClient.sql("insert into journal (order_id, amount) values (?, ?)")
			.params(orderId, amount)
			.update();
	}
}
