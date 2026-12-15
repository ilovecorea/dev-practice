package com.example.demo.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.ExpectedCount.times;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServiceUnavailable;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;

// 5편과 같이 MockRestServiceServer 를 rate 그룹의 빌더에 연결하고, 요청마다 기대 호출 횟수를 지정해 재시도 횟수를 확인한다.
// rate.retry.delay 를 10밀리초로 바꿔 테스트 시간을 줄였다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = "rate.retry.delay=10ms")
@ActiveProfiles("client")
class RateServiceRetryTest {

	@Autowired
	RateService rateService;

	@Autowired
	MockServerHolder holder;

	@AfterEach
	void reset() {
		holder.server.reset();
	}

	@Test
	void 서버_오류는_두_번까지_재시도한다() {
		holder.server.expect(times(2), requestTo("http://localhost:18090/rates/USD?delayMs=0"))
			.andRespond(withServiceUnavailable());
		holder.server.expect(once(), requestTo("http://localhost:18090/rates/USD?delayMs=0"))
			.andRespond(withSuccess("""
					{"currency":"USD","rate":1385.50,"baseDate":"2026-12-14"}
					""", MediaType.APPLICATION_JSON));

		ExchangeRate rate = rateService.getRate("USD", 0);

		assertThat(rate.currency()).isEqualTo("USD");
		holder.server.verify();
	}

	@Test
	void 클라이언트_오류는_재시도하지_않는다() {
		holder.server.expect(once(), requestTo("http://localhost:18090/rates/KRW?delayMs=0"))
			.andRespond(withResourceNotFound());

		assertThatThrownBy(() -> rateService.getRate("KRW", 0)).isInstanceOf(RateApiException.class)
			.isNotInstanceOf(RateServerException.class);
		holder.server.verify();
	}

	// 아래 두 클래스는 원고에서 "5편의 테스트와 같으므로 생략"한 부분이다.
	static class MockServerHolder {
		MockRestServiceServer server;
	}

	@TestConfiguration
	static class MockServerConfig {

		@Bean
		MockServerHolder mockServerHolder() {
			return new MockServerHolder();
		}

		@Bean
		RestClientHttpServiceGroupConfigurer mockServerConfigurer(MockServerHolder holder) {
			return (groups) -> groups.filterByName("rate")
				.forEachClient((group, builder) -> holder.server = MockRestServiceServer.bindTo(builder).build());
		}
	}
}
