package com.example.demo;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RequestIdFilter extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String requestId = UUID.randomUUID().toString().substring(0, 8);
		MDC.put("requestId", requestId);
		response.setHeader("X-Request-Id", requestId);
		try {
			chain.doFilter(request, response);
		}
		finally {
			MDC.remove("requestId");
		}
	}
}

// 11편 "MDC로 요청 ID 기록": 요청마다 8자리 요청 ID 를 만들어 MDC 와 X-Request-Id 응답 헤더에 넣는다.
// 로그 패턴의 %X{requestId} 가 이 값을 출력하고, 요청이 끝나면 MDC 에서 지운다.
