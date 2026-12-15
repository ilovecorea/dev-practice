package com.example.demo.client;

import java.nio.charset.StandardCharsets;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;

// @EnableResilientMethods 를 붙여야 @Retryable 과 @ConcurrencyLimit 이 동작한다.
// 5편의 요청 ID 헤더 설정은 이번 실습과 관계없어 뺐다.
@Configuration(proxyBeanMethods = false)
@Profile("client")
@EnableResilientMethods
@ImportHttpServices(group = "rate", types = { ExchangeRateClient.class, PaymentClient.class })
public class RateClientConfig {

	// 다시 호출하면 성공할 수 있는 5xx 는 RateServerException 으로, 다시 호출해도 결과가 같은 4xx 는
	// RateApiException 으로 나눠 던진다. 재시도 대상은 RateServerException 만 고른다.
	@Bean
	RestClientHttpServiceGroupConfigurer rateGroupConfigurer() {
		return (groups) -> groups.filterByName("rate").forEachClient((group, builder) -> builder
			.defaultStatusHandler((status) -> status.isError(), (request, response) -> {
				String responseBody = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
				int status = response.getStatusCode().value();
				if (status >= 500) {
					throw new RateServerException(status, responseBody);
				}
				throw new RateApiException(status, responseBody);
			}));
	}
}
