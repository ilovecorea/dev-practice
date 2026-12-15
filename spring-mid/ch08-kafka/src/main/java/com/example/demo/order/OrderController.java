package com.example.demo.order;

import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// producer 프로필의 주문 API. 고객 번호를 키로 메시지를 보내고, 저장된 파티션과 오프셋을 돌려준다.
// 같은 키의 메시지는 같은 파티션에 들어가므로 고객 한 명의 주문은 보낸 순서대로 처리된다.
@RestController
@Profile("producer")
public class OrderController {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

	public OrderController(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	@PostMapping("/orders")
	public Map<String, Object> order(@RequestParam String customerId, @RequestParam long amount) throws Exception {
		OrderEvent event = new OrderEvent(UUID.randomUUID().toString().substring(0, 8), customerId, amount);
		SendResult<String, OrderEvent> result = kafkaTemplate.send("orders", customerId, event).get();
		var metadata = result.getRecordMetadata();
		log.info("발행 orderId={} key={} partition={} offset={}", event.orderId(), customerId, metadata.partition(),
				metadata.offset());
		return Map.of("orderId", event.orderId(), "partition", metadata.partition(), "offset", metadata.offset());
	}
}
