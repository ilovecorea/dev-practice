package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// SecurityFilterChain 빈을 등록하면 Spring Boot 의 기본 접근 규칙은 적용되지 않는다.
// 규칙은 위에서부터 처음 일치하는 하나만 적용되므로 좁은 규칙을 먼저 적는다.
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain apiSecurity(HttpSecurity http, ProblemDetailSecurityHandler handler) throws Exception {
		http
			.authorizeHttpRequests((auth) -> auth
				.requestMatchers("/api/public/**").permitAll()
				.requestMatchers(HttpMethod.POST, "/api/members").hasRole("ADMIN")
				.requestMatchers("/api/**").hasAnyRole("USER", "ADMIN")
				.anyRequest().denyAll())
			.httpBasic(Customizer.withDefaults())
			// 세션과 쿠키를 쓰지 않는 API 이므로 CSRF 검사를 끈다.
			.csrf((csrf) -> csrf.disable())
			.sessionManagement((session) -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			// 401 과 403 응답 본문을 ProblemDetail JSON 으로 만든다.
			.exceptionHandling((ex) -> ex
				.authenticationEntryPoint(handler)
				.accessDeniedHandler(handler));
		return http.build();
	}

	// 저장된 비밀번호의 {bcrypt} 같은 접두어를 보고 비교 방식을 고르는 DelegatingPasswordEncoder 를 만든다.
	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}
}
