package com.example.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

// 원고의 "DLT 확인"과 "ErrorHandlingDeserializer" 절. DeadLetterListener 가 남긴 로그로 DLT 에 들어온 메시지를 확인한다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles({ "consumer", "dlt" })
@Testcontainers
@DirtiesContext
@ExtendWith(OutputCaptureExtension.class)
class DeadLetterTest {

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.4.0");

	@Autowired
	KafkaTemplate<String, OrderEvent> kafkaTemplate;

	@Autowired
	SettlementListener listener;

	static long count(String output, String text) {
		return output.lines().filter((line) -> line.contains(text)).count();
	}

	@Test
	void 재시도하지_않을_예외는_한_번에_재시도할_예외는_세_번_실패한_뒤_DLT로_간다(CapturedOutput output) {
		kafkaTemplate.send("orders", "C9", new OrderEvent("D-1", "C9", -3));
		kafkaTemplate.send("orders", "C8", new OrderEvent("D-2", "C8", 0));

		await().atMost(Duration.ofSeconds(30)).until(() -> output.getOut().contains("DLT 수신 key=C9")
				&& output.getOut().contains("DLT 수신 key=C8"));
		assertThat(output.getOut()).contains("원인=java.lang.IllegalArgumentException 값={\"orderId\":\"D-1\"")
			.contains("원인=java.lang.IllegalStateException 값={\"orderId\":\"D-2\"");
		assertThat(count(output.getOut(), "orderId=D-1 amount=-3")).isEqualTo(1);
		assertThat(count(output.getOut(), "orderId=D-2 amount=0")).isEqualTo(3);
	}

	@Test
	void JSON이_아닌_메시지도_DLT로_보내고_다음_메시지를_처리한다(CapturedOutput output) {
		// 콘솔 생산자처럼 클래스 이름 헤더 없이 문자열을 보내는 생산자를 만든다.
		var stringTemplate = new KafkaTemplate<String, String>(new DefaultKafkaProducerFactory<>(Map.of(
				ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
				ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
				ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class)));
		stringTemplate.send("orders", "C7", "not-json");
		kafkaTemplate.send("orders", "C7", new OrderEvent("D-3", "C7", 900));

		await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> assertThat(listener.settled()).contains("D-3"));
		await().atMost(Duration.ofSeconds(10)).until(() -> output.getOut()
			.contains("원인=org.springframework.kafka.support.serializer.DeserializationException"));
	}
}
