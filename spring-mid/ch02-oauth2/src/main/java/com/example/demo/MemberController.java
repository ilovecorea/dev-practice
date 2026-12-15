package com.example.demo;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// /me 는 웹 체인(OIDC 로그인)이, /api/** 는 API 체인(JWT)이 처리한다.
@RestController
public class MemberController {

	@GetMapping("/")
	public Map<String, String> home() {
		return Map.of("message", "회원 시스템");
	}

	@GetMapping("/me")
	public Map<String, Object> me(@AuthenticationPrincipal OidcUser user) {
		return Map.of(
			"name", user.getPreferredUsername(),
			"email", user.getEmail(),
			"authorities", user.getAuthorities().toString());
	}

	@GetMapping("/api/members")
	public Map<String, Object> members(Authentication authentication) {
		return Map.of(
			"caller", authentication.getName(),
			"authorities", authentication.getAuthorities().toString(),
			"members", List.of("홍길동", "김철수"));
	}

	@GetMapping("/api/admin/stats")
	public Map<String, Integer> stats() {
		return Map.of("members", 2);
	}
}
