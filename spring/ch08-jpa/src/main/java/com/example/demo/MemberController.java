package com.example.demo;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 8편: 6편의 Map 대신 MemberRepository 로 PostgreSQL 에 저장하고 조회한다.
@RestController
@RequestMapping("/members")
public class MemberController {

	private final MemberRepository memberRepository;

	public MemberController(MemberRepository memberRepository) {
		this.memberRepository = memberRepository;
	}

	@PostMapping
	public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberCreateRequest request) {
		Member member = memberRepository.save(new Member(request.name(), request.email(), request.age()));
		return ResponseEntity.created(URI.create("/members/" + member.getId())).body(MemberResponse.from(member));
	}

	@GetMapping("/{id}")
	public MemberResponse get(@PathVariable Long id) {
		return memberRepository.findById(id)
			.map(MemberResponse::from)
			.orElseThrow(() -> new MemberNotFoundException(id));
	}

	@GetMapping
	public List<MemberResponse> search(@RequestParam(defaultValue = "0") int minAge) {
		return memberRepository.findByAgeGreaterThanEqualOrderByAgeDesc(minAge).stream()
			.map(MemberResponse::from)
			.toList();
	}

	@GetMapping("/by-email")
	public MemberResponse getByEmail(@RequestParam String email) {
		return memberRepository.findByEmail(email)
			.map(MemberResponse::from)
			.orElseThrow(() -> new MemberNotFoundException(null));
	}
}
