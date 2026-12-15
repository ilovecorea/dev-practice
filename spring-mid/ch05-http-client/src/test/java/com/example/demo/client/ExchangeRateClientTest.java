package com.example.demo.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;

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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("client")
class ExchangeRateClientTest {

	@Autowired
	ExchangeRateClient client;

	@Autowired
	MockServerHolder holder;

	@AfterEach
	void reset() {
		holder.server.reset();
	}

	@Test
	void 환율을_받아_레코드로_바꾼다() {
		holder.server.expect(requestTo("http://localhost:18090/rates/USD?delayMs=0"))
			.andExpect(header("X-Request-Id", notNullValue()))
			.andRespond(withSuccess("""
					{"currency":"USD","rate":1385.50,"baseDate":"2026-12-14"}
					""", MediaType.APPLICATION_JSON));

		ExchangeRate rate = client.getRate("USD", 0);

		assertThat(rate.rate()).isEqualByComparingTo(new BigDecimal("1385.50"));
		assertThat(rate.baseDate()).hasToString("2026-12-14");
		holder.server.verify();
	}

	@Test
	void 오류_응답은_RateApiException으로_바꾼다() {
		holder.server.expect(requestTo("http://localhost:18090/rates/KRW?delayMs=0"))
			.andRespond(withResourceNotFound().body("{\"code\":\"E404\"}"));

		assertThatThrownBy(() -> client.getRate("KRW", 0))
			.isInstanceOf(RateApiException.class)
			.hasMessageContaining("status=404");
	}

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
