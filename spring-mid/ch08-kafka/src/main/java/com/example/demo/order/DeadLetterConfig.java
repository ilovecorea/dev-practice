package com.example.demo.order;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

// dlt 프로필. CommonErrorHandler 빈이 있으면 Spring Boot 가 리스너 컨테이너에 적용한다.
// 1초 간격으로 두 번 재시도(모두 세 번 시도)한 뒤 실패한 메시지를 orders-dlt 토픽으로 보낸다.
// IllegalArgumentException 은 재시도하지 않고 바로 DLT 로 보낸다.
@Configuration(proxyBeanMethods = false)
@Profile("dlt")
public class DeadLetterConfig {

	@Bean
	NewTopic ordersDeadLetterTopic() {
		return TopicBuilder.name("orders-dlt").partitions(3).replicas(1).build();
	}

	@Bean
	DefaultErrorHandler errorHandler(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
		DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);
		DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000, 2));
		handler.addNotRetryableExceptions(IllegalArgumentException.class);
		return handler;
	}
}
