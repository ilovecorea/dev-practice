package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.events.IncompleteEventPublications;

/**
 * 「이벤트로 모듈 연결」 절. 주문을 넣으면 재고 모듈이 커밋 뒤에 재고를 줄이고,
 * 처리 결과가 event_publication 테이블의 status 열에 남는다. 실패한 이벤트는 다시 처리할 수 있다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EventPublicationTests {

	@LocalServerPort
	int port;

	@Autowired
	JdbcClient jdbc;

	@Autowired
	IncompleteEventPublications incomplete;

	@Test
	void eventsAreRecordedAndFailedOnesCanBeResubmitted() throws Exception {
		// 다른 테스트와 같은 DB 를 쓰므로 글의 처음 상태(재고 5개, 주문과 이벤트 기록 없음)로 되돌린다.
		this.jdbc.sql("delete from event_publication").update();
		this.jdbc.sql("delete from orders").update();
		this.jdbc.sql("update stock set quantity = 5 where item = '키보드'").update();

		// 재고가 충분한 주문: 이벤트 처리가 끝나면 재고가 3개가 되고, 기록은 COMPLETED 다.
		long first = placeOrder(2);
		waitUntil(() -> stock() == 3);
		waitUntil(() -> List.of("COMPLETED").equals(statusOf(first)));

		// 재고가 부족한 주문: 주문은 커밋되지만 이벤트 처리는 실패하고, 기록은 FAILED 로 남는다.
		long second = placeOrder(10);
		waitUntil(() -> List.of("FAILED").equals(statusOf(second)));
		assertThat(this.jdbc.sql("select count(*) from orders").query(Long.class).single()).isEqualTo(2);
		assertThat(stock()).isEqualTo(3);

		// 재고를 채우고 실패한 이벤트를 다시 처리한다.
		// 글은 spring.modulith.events.republish-outstanding-events-on-restart=true 로 앱을 다시 시작했다.
		// 여기서는 같은 일을 하는 API(IncompleteEventPublications)를 직접 호출한다.
		this.jdbc.sql("update stock set quantity = 20 where item = '키보드'").update();
		this.incomplete.resubmitIncompletePublications(publication -> true);
		waitUntil(() -> List.of("COMPLETED").equals(statusOf(second)));
		assertThat(this.jdbc.sql("select completion_attempts from event_publication where serialized_event like ?")
			.param("%\"orderId\":" + second + ",%")
			.query(Integer.class)
			.single()).isEqualTo(2);
		assertThat(stock()).isEqualTo(10);
	}

	// curl -s -X POST localhost:8088/orders --data-urlencode item=키보드 -d quantity=<수량>
	long placeOrder(int quantity) throws Exception {
		HttpResponse<String> response = HttpClient.newHttpClient()
			.send(HttpRequest.newBuilder(URI.create("http://localhost:" + this.port + "/orders"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString("item=%ED%82%A4%EB%B3%B4%EB%93%9C&quantity=" + quantity))
				.build(), HttpResponse.BodyHandlers.ofString());
		assertThat(response.statusCode()).isEqualTo(200);
		return Long.parseLong(response.body());
	}

	int stock() {
		return this.jdbc.sql("select quantity from stock where item = '키보드'").query(Integer.class).single();
	}

	List<String> statusOf(long orderId) {
		return this.jdbc.sql("select status from event_publication where serialized_event like ?")
			.param("%\"orderId\":" + orderId + ",%")
			.query(String.class)
			.list();
	}

	// 이벤트는 별도 스레드에서 처리되므로, 조건이 맞을 때까지 최대 10초 기다린다.
	static void waitUntil(Supplier<Boolean> condition) throws InterruptedException {
		long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
		while (!condition.get()) {
			assertThat(System.nanoTime()).as("조건을 기다리다 시간이 지났습니다").isLessThan(deadline);
			Thread.sleep(100);
		}
	}

}
