package com.example.demo.order;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// consumer 프로필의 정산 소비자. 소비자 그룹은 groupId(settlement)로 정한다.
// 금액이 음수면 재시도해도 소용없는 예외(IllegalArgumentException)를, 0이면 일시적인 장애를 흉내 낸 예외를 던진다.
@Component
@Profile("consumer")
public class SettlementListener {

	private static final Logger log = LoggerFactory.getLogger(SettlementListener.class);

	private final List<String> settled = new CopyOnWriteArrayList<>();

	public List<String> settled() {
		return settled;
	}

	@KafkaListener(topics = "orders", groupId = "settlement")
	public void onOrder(ConsumerRecord<String, OrderEvent> record) {
		OrderEvent event = record.value();
		log.info("수신 partition={} offset={} key={} orderId={} amount={}", record.partition(), record.offset(),
				record.key(), event.orderId(), event.amount());
		if (event.amount() < 0) {
			throw new IllegalArgumentException("금액 오류 orderId=" + event.orderId());
		}
		if (event.amount() == 0) {
			throw new IllegalStateException("정산 DB 연결 실패 orderId=" + event.orderId());
		}
		settled.add(event.orderId());
	}
}
