package com.example.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("consumer")
@Testcontainers
// 원고에 없는 줄. 테스트가 끝나면 컨텍스트를 닫아, 멈춘 컨테이너에 접속하려는 소비자가 남지 않게 한다.
@DirtiesContext
class SettlementListenerTest {

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.4.0");

	@Autowired
	KafkaTemplate<String, OrderEvent> kafkaTemplate;

	@Autowired
	SettlementListener listener;

	@Test
	void 주문_메시지를_받아_정산한다() {
		kafkaTemplate.send("orders", "C1", new OrderEvent("T-1", "C1", 10000));

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> assertThat(listener.settled()).contains("T-1"));
	}
}
