package com.example.bank;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// 4편 조치: 값을 바꾸는 요청은 세션에 저장한 CSRF 토큰과 요청 헤더의 토큰이 같을 때만 처리한다.
@Component
public class CsrfInterceptor implements HandlerInterceptor {
    public static final String SESSION_KEY = "csrfToken";
    public static final String HEADER = "X-CSRF-TOKEN";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("GET".equals(request.getMethod())) {
            return true; // 조회 요청은 값을 바꾸지 않으므로 검사하지 않는다.
        }
        HttpSession session = request.getSession(false);
        String saved = session == null ? null : (String) session.getAttribute(SESSION_KEY);
        String sent = request.getHeader(HEADER);
        if (saved == null || sent == null
                || !MessageDigest.isEqual(saved.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF 토큰이 맞지 않습니다.");
            return false;
        }
        return true;
    }
}
