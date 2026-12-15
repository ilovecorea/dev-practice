package com.example.demo;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 6편 "요청 매핑": 회원을 메모리(Map)에 저장하는 REST API. 데이터베이스는 8편에서 붙인다.
@RestController
@RequestMapping("/members")
public class MemberController {

	private final Map<Long, Member> store = new ConcurrentHashMap<>();
	private final AtomicLong sequence = new AtomicLong();

	// size 가 100을 넘으면 메서드 검증(HandlerMethodValidationException)으로 400 응답
	@GetMapping
	public List<Member> list(@RequestParam(defaultValue = "10") @Max(100) int size) {
		return store.values().stream().limit(size).toList();
	}

	// id 가 0 이하면 400, 없는 회원이면 본문 없는 404
	@GetMapping("/{id}")
	public ResponseEntity<Member> get(@PathVariable @Positive Long id) {
		Member member = store.get(id);
		if (member == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(member);
	}

	// 201 과 Location 헤더
	@PostMapping
	public ResponseEntity<Member> create(@Valid @RequestBody MemberCreateRequest request) {
		long id = sequence.incrementAndGet();
		Member member = new Member(id, request.name(), request.email(), request.age());
		store.put(id, member);
		return ResponseEntity.created(URI.create("/members/" + id)).body(member);
	}

	// 204 No Content
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		store.remove(id);
		return ResponseEntity.noContent().build();
	}
}
