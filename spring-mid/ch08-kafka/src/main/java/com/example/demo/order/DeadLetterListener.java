package com.example.demo.order;

import java.nio.ByteBuffer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// DLT 의 메시지를 확인하는 소비자. 원래 형식이 아닐 수 있으므로 값을 문자열로 읽는다.
// 실패 원인과 원래 오프셋은 Spring Kafka 가 붙인 kafka_dlt-* 헤더에서 읽는다.
@Component
@Profile("dlt")
public class DeadLetterListener {

	private static final Logger log = LoggerFactory.getLogger(DeadLetterListener.class);

	@KafkaListener(topics = "orders-dlt", groupId = "settlement-dlt",
			properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
	public void onDeadLetter(ConsumerRecord<String, String> record) {
		Header cause = record.headers().lastHeader("kafka_dlt-exception-cause-fqcn");
		Header offset = record.headers().lastHeader("kafka_dlt-original-offset");
		log.warn("DLT 수신 key={} 원래 offset={} 원인={} 값={}", record.key(),
				offset == null ? "-" : ByteBuffer.wrap(offset.value()).getLong(),
				cause == null ? "-" : new String(cause.value()), record.value());
	}
}
