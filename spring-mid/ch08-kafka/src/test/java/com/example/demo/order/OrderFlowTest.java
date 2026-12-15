package com.example.demo.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import tools.jackson.databind.json.JsonMapper;

// 원고의 "키와 파티션" 절. 생산자와 소비자 프로필을 함께 켜고, 주문 API 로 보낸 메시지를 소비자가 받는지 확인한다.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({ "producer", "consumer" })
@Testcontainers
@DirtiesContext
class OrderFlowTest {

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.4.0");

	@Autowired
	MockMvcTester mvc;

	@Autowired
	SettlementListener listener;

	final JsonMapper json = JsonMapper.builder().build();

	Map<?, ?> order(String customerId) throws Exception {
		var result = mvc.post().uri("/orders?customerId={c}&amount=10000", customerId).exchange();
		return json.readValue(result.getResponse().getContentAsString(), Map.class);
	}

	@Test
	void 같은_키의_주문은_같은_파티션에_차례로_쌓인다() throws Exception {
		List<Map<?, ?>> c1 = new ArrayList<>();
		for (String customer : List.of("C1", "C2", "C3", "C1", "C2", "C1")) {
			Map<?, ?> result = order(customer);
			if (customer.equals("C1")) {
				c1.add(result);
			}
		}

		Object partition = c1.getFirst().get("partition");
		assertThat(c1).allSatisfy((r) -> assertThat(r.get("partition")).isEqualTo(partition));
		List<Integer> offsets = c1.stream().map((r) -> ((Number) r.get("offset")).intValue()).toList();
		assertThat(offsets).isSorted().doesNotHaveDuplicates();

		List<String> ids = c1.stream().map((r) -> (String) r.get("orderId")).toList();
		await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> assertThat(listener.settled()).containsAll(ids));
		// 한 파티션의 메시지는 보낸 순서대로 처리된다.
		assertThat(listener.settled().stream().filter(ids::contains).toList()).containsExactlyElementsOf(ids);
	}
}
