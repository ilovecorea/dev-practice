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

// 9편: 8편의 리포지토리 대신 MyBatis 매퍼로 저장하고 조회한다.
@RestController
@RequestMapping("/members")
public class MemberController {

	private final MemberMapper memberMapper;

	public MemberController(MemberMapper memberMapper) {
		this.memberMapper = memberMapper;
	}

	// insert 뒤에 다시 조회해, 데이터베이스가 채운 created_at 까지 돌려준다.
	@PostMapping
	public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberCreateRequest request) {
		Member member = new Member(request.name(), request.email(), request.age());
		memberMapper.insert(member);
		Member saved = memberMapper.findById(member.getId()).orElseThrow();
		return ResponseEntity.created(URI.create("/members/" + saved.getId())).body(MemberResponse.from(saved));
	}

	@GetMapping("/{id}")
	public MemberResponse get(@PathVariable Long id) {
		return memberMapper.findById(id).map(MemberResponse::from).orElseThrow(() -> new MemberNotFoundException(id));
	}

	@GetMapping
	public List<MemberResponse> search(@RequestParam(required = false) String name,
			@RequestParam(required = false) Integer minAge) {
		return memberMapper.search(name, minAge).stream().map(MemberResponse::from).toList();
	}

	// "#{}와 ${}의 차이" 실습용. 실제 서비스에 두면 안 되는 API 다.
	@GetMapping("/unsafe")
	public List<MemberResponse> searchUnsafe(@RequestParam String name) {
		return memberMapper.searchUnsafe(name).stream().map(MemberResponse::from).toList();
	}
}
