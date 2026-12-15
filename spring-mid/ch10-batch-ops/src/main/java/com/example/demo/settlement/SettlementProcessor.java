package com.example.demo.settlement;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.dao.TransientDataAccessResourceException;

// 9편의 처리기에 시험용 코드 두 가지를 더했다.
//  - failTimes: 주문 번호가 00300 으로 끝나는 주문을 그 횟수만큼 일시적인 DB 오류로 실패시킨다(재시도 실습).
//  - delayMs: 항목마다 그만큼 기다린다(처리기 동시 실행 실습). 시도 횟수는 AtomicInteger 로 세어 여러 스레드에서도 정확하다.
public class SettlementProcessor implements ItemProcessor<OrderLine, Settlement> {

	private static final Logger log = LoggerFactory.getLogger(SettlementProcessor.class);

	private final LocalDate settleDate;

	private final int failTimes;

	private final AtomicInteger attempts = new AtomicInteger();

	private final long delayMs;

	public SettlementProcessor(LocalDate settleDate, int failTimes, long delayMs) {
		this.settleDate = settleDate;
		this.failTimes = failTimes;
		this.delayMs = delayMs;
	}

	@Override
	public Settlement process(OrderLine line) {
		if (failTimes > 0 && line.orderId().endsWith("00300")) {
			int attempt = attempts.incrementAndGet();
			log.info("주문 {} 처리 시도 {}회차", line.orderId(), attempt);
			if (attempt <= failTimes) {
				throw new TransientDataAccessResourceException("일시적인 DB 오류(시험용)");
			}
		}
		if (delayMs > 0) {
			try {
				Thread.sleep(delayMs);
			}
			catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
		if (line.amount() <= 0) {
			return null;
		}
		long fee = line.amount() * 3 / 100;
		return new Settlement(line.orderId(), line.customerId(), line.amount(), fee, settleDate);
	}
}
