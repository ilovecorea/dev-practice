package com.example.demo;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 10편: POST /tx/{mode} 로 MemberService 의 메서드 하나를 실행하고, 결과와 두 테이블의 행 수를 돌려준다.
@RestController
@RequestMapping("/tx")
public class TxController {

	private final MemberService memberService;
	private final MemberMapper memberMapper;
	private final AuditMapper auditMapper;
	private final AtomicInteger seq = new AtomicInteger();

	public TxController(MemberService memberService, MemberMapper memberMapper, AuditMapper auditMapper) {
		this.memberService = memberService;
		this.memberMapper = memberMapper;
		this.auditMapper = auditMapper;
	}

	@PostMapping("/{mode}")
	public Map<String, Object> run(@PathVariable String mode, @RequestParam(defaultValue = "true") boolean fail) {
		Member m = new Member("회원" + seq.incrementAndGet(), "user" + seq.get() + "@example.com", 30);
		String result = "ok";
		try {
			switch (mode) {
				case "none" -> memberService.registerWithoutTx(m, fail);
				case "required" -> memberService.register(m, fail);
				case "checked" -> memberService.registerChecked(m, fail);
				case "checked-rollback" -> memberService.registerCheckedRollback(m, fail);
				case "self" -> memberService.registerSelfCall(m, fail);
				case "requires-new" -> memberService.registerWithNewAudit(m, fail);
				case "readonly" -> memberService.registerReadOnly(m);
				case "package" -> memberService.registerPackagePrivate(m, fail);
				default -> throw new IllegalArgumentException(mode);
			}
		}
		catch (Exception ex) {
			result = ex.getClass().getSimpleName() + ": " + ex.getMessage();
		}
		return Map.of("result", result, "member", memberMapper.count(), "audit", auditMapper.count());
	}

	@GetMapping("/isolation")
	public Map<String, String> isolation() {
		return Map.of("default", memberService.defaultIsolation(), "repeatableRead", memberService.repeatableRead());
	}

	@PostMapping("/reset")
	public void reset() {
		auditMapper.reset();
	}
}
