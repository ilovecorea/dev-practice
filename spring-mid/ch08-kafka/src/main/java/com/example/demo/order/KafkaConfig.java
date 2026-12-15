package com.example.demo.order;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// NewTopic 빈으로 등록한 토픽은 앱이 시작할 때 Spring Boot 가 Kafka 에 만든다.
// 파티션은 3개, 복제본은 Kafka 컨테이너가 하나뿐이므로 1개로 정했다.
@Configuration(proxyBeanMethods = false)
public class KafkaConfig {

	@Bean
	NewTopic ordersTopic() {
		return TopicBuilder.name("orders").partitions(3).replicas(1).build();
	}
}
