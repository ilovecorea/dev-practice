// 3.5 에서 HTTP 인터페이스의 프록시를 직접 만들어 빈으로 등록하는 조각(원고 5편 "버전별 차이").
// requestInterceptor(...), defaultStatusHandler(...) 는 원고에서도 생략한 부분이라 그대로는 컴파일되지 않는다.

@Bean
ExchangeRateClient exchangeRateClient(RestClient.Builder builder) {
	RestClient restClient = builder.clone()
		.baseUrl("http://localhost:18090")
		.requestFactory(ClientHttpRequestFactoryBuilder.detect()
			.build(ClientHttpRequestFactorySettings.defaults().withReadTimeout(Duration.ofSeconds(2))))
		.requestInterceptor(...)
		.defaultStatusHandler(...)
		.build();
	return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
		.build()
		.createClient(ExchangeRateClient.class);
}
