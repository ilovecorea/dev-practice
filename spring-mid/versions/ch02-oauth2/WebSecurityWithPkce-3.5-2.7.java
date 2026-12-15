// 3.5, 2.7 에서 클라이언트 비밀값이 있어도 PKCE 를 쓰게 하는 웹 체인 설정 조각(원고 2편 "버전별 차이").
// 4.2(Spring Security 7)는 PKCE 를 기본으로 쓰므로 이 설정이 필요 없다.

	@Bean
	@Order(2)
	SecurityFilterChain webSecurity(HttpSecurity http, ClientRegistrationRepository clients) throws Exception {
		DefaultOAuth2AuthorizationRequestResolver resolver =
			new DefaultOAuth2AuthorizationRequestResolver(clients, "/oauth2/authorization");
		resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());
		http
			.authorizeHttpRequests((auth) -> auth
				.requestMatchers("/").permitAll()
				.anyRequest().authenticated())
			.oauth2Login((login) -> login
				.authorizationEndpoint((endpoint) -> endpoint.authorizationRequestResolver(resolver)));
		return http.build();
	}
