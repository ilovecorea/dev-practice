package com.example.demo;

import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// /me 는 요청을 처리한 서버의 포트와 세션 ID 를 돌려준다.
// /cart 는 세션에 마지막으로 담은 상품을 저장하고 읽는다.
@RestController
public class SessionController {

	@Value("${server.port}")
	private int port;

	@GetMapping("/me")
	public Map<String, Object> me(Authentication authentication, HttpSession session) {
		return Map.of(
			"port", port,
			"user", authentication.getName(),
			"sessionId", session.getId(),
			"timeoutSeconds", session.getMaxInactiveInterval());
	}

	@PostMapping("/cart")
	public Map<String, Object> add(@RequestParam String name, HttpSession session) {
		session.setAttribute("lastItem", new CartItem(name, 1));
		return Map.of("port", port, "lastItem", name);
	}

	@GetMapping("/cart")
	public Map<String, Object> lastItem(HttpSession session) {
		CartItem item = (CartItem) session.getAttribute("lastItem");
		return Map.of("port", port, "lastItem", item == null ? "" : item.getName());
	}
}
