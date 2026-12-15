package com.example.demo.settlement;

import java.time.LocalDate;

import org.springframework.batch.infrastructure.item.ItemProcessor;

// 금액이 0 이하인 주문은 null 을 반환해 쓰기 대상에서 뺀다. 실행 이력에는 걸러낸 건수(filter_count)로 기록된다.
// Spring Batch 6 부터 ItemProcessor 는 org.springframework.batch.infrastructure.item 패키지에 있다.
public class SettlementProcessor implements ItemProcessor<OrderLine, Settlement> {

	private final LocalDate settleDate;

	public SettlementProcessor(LocalDate settleDate) {
		this.settleDate = settleDate;
	}

	@Override
	public Settlement process(OrderLine line) {
		if (line.amount() <= 0) {
			return null;
		}
		long fee = line.amount() * 3 / 100;
		return new Settlement(line.orderId(), line.customerId(), line.amount(), fee, settleDate);
	}
}
