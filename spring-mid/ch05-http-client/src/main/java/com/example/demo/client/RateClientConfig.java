package com.example.demo.client;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;

// ExchangeRateClient 를 rate 그룹으로 등록한다. 그룹의 주소와 응답 대기 시간은
// application.yaml 의 spring.http.serviceclient.rate 아래에 적는다.
@Configuration(proxyBeanMethods = false)
@Profile("client")
@ImportHttpServices(group = "rate", types = ExchangeRateClient.class)
public class RateClientConfig {

	// rate 그룹의 클라이언트에만 요청 ID 헤더를 넣고, 4xx, 5xx 응답을 RateApiException 으로 바꾼다.
	@Bean
	RestClientHttpServiceGroupConfigurer rateGroupConfigurer() {
		return (groups) -> groups.filterByName("rate").forEachClient((group, builder) -> builder
			.requestInterceptor((request, body, execution) -> {
				request.getHeaders().add("X-Request-Id", UUID.randomUUID().toString());
				return execution.execute(request, body);
			})
			.defaultStatusHandler((status) -> status.isError(), (request, response) -> {
				String responseBody = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
				throw new RateApiException(response.getStatusCode().value(), responseBody);
			}));
	}
}
