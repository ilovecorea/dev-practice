package com.example.bank;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final LoginCheckInterceptor loginCheck;
    private final CsrfInterceptor csrf;
    private final LoginRateLimiter loginLimit;

    public WebConfig(LoginCheckInterceptor loginCheck, CsrfInterceptor csrf, LoginRateLimiter loginLimit) {
        this.loginCheck = loginCheck;
        this.csrf = csrf;
        this.loginLimit = loginLimit;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 10편 조치: 로그인 요청은 IP별 요청 수를 먼저 확인한다.
        registry.addInterceptor(loginLimit).addPathPatterns("/login");
        // 로그인 확인을 먼저 하고, 그다음에 CSRF 토큰을 확인한다.
        registry.addInterceptor(loginCheck).addPathPatterns("/accounts", "/account", "/statements", "/me", "/phone");
        registry.addInterceptor(csrf).addPathPatterns("/phone");
    }
}
