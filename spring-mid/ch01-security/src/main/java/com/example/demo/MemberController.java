package com.example.demo;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 공지 조회는 누구나, 회원 조회는 로그인한 사용자만, 등록과 삭제는 관리자만 할 수 있게 설정한다.
// URL 규칙은 SecurityConfig 에, 삭제의 관리자 규칙은 메서드의 @PreAuthorize 에 적었다.
@RestController
@RequestMapping("/api")
public class MemberController {

	@GetMapping("/public/notice")
	public Map<String, String> notice() {
		return Map.of("notice", "점검 공지 없음");
	}

	@GetMapping("/members")
	public List<String> members() {
		return List.of("홍길동", "김철수");
	}

	@PostMapping("/members")
	public ResponseEntity<Void> create() {
		return ResponseEntity.status(201).build();
	}

	// @AuthenticationPrincipal 을 붙인 매개변수에는 인증된 사용자 객체가 들어온다.
	@GetMapping("/me")
	public Map<String, Object> me(@AuthenticationPrincipal UserDetails user) {
		return Map.of("username", user.getUsername(), "authorities", user.getAuthorities().toString());
	}

	// URL 규칙은 /api/** 를 USER 에게도 허용하지만, 이 메서드는 관리자만 호출할 수 있다.
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/members/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		return ResponseEntity.noContent().build();
	}
}
