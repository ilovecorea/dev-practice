package com.example.hello;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** 모든 응답에 브라우저 보안 헤더를 추가한다. */
@Component
public class SecurityHeadersFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        // 브라우저가 응답의 Content-Type을 추측해 다른 형식으로 해석하지 않게 한다
        response.setHeader("X-Content-Type-Options", "nosniff");
        // 다른 사이트의 페이지가 이 응답을 리소스로 불러가지 못하게 한다
        response.setHeader("Cross-Origin-Resource-Policy", "same-origin");
        chain.doFilter(request, response);
    }
}
