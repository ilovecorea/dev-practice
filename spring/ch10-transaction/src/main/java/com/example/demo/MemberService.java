package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

// 10편: 회원 등록과 감사 기록을 여러 트랜잭션 설정으로 실행해 비교한다.
// fail 이 true 면 두 SQL 을 실행한 뒤 예외를 던진다.
@Service
public class MemberService {

	private final MemberMapper memberMapper;
	private final AuditMapper auditMapper;
	private final AuditService auditService;

	public MemberService(MemberMapper memberMapper, AuditMapper auditMapper, AuditService auditService) {
		this.memberMapper = memberMapper;
		this.auditMapper = auditMapper;
		this.auditService = auditService;
	}

	// "트랜잭션 없는 SQL 실행": SQL 마다 따로 커밋되어, 예외가 나도 두 행이 남는다.
	public void registerWithoutTx(Member member, boolean fail) {
		memberMapper.insert(member);
		auditMapper.insert(member.getEmail(), "JOIN");
		failIf(fail);
	}

	// "@Transactional 적용": 언체크 예외가 나면 두 SQL 을 함께 롤백한다.
	@Transactional
	public void register(Member member, boolean fail) {
		memberMapper.insert(member);
		auditMapper.insert(member.getEmail(), "JOIN");
		failIf(fail);
	}

	// "체크 예외와 롤백 규칙": 체크 예외는 기본으로 커밋한다.
	@Transactional
	public void registerChecked(Member member, boolean fail) throws AuditException {
		memberMapper.insert(member);
		auditMapper.insert(member.getEmail(), "JOIN");
		if (fail) {
			throw new AuditException("감사 기록 확인 실패");
		}
	}

	// rollbackFor 로 체크 예외도 롤백하게 한다.
	@Transactional(rollbackFor = Exception.class)
	public void registerCheckedRollback(Member member, boolean fail) throws AuditException {
		memberMapper.insert(member);
		auditMapper.insert(member.getEmail(), "JOIN");
		if (fail) {
			throw new AuditException("감사 기록 확인 실패");
		}
	}

	// "프록시와 자기 호출": 같은 객체 안에서 부르면 프록시를 거치지 않아 트랜잭션이 시작되지 않는다.
	public void registerSelfCall(Member member, boolean fail) {
		register(member, fail);
	}

	// "메서드 접근 제어자": Spring Framework 6.0 부터 클래스 기반 프록시는 package-private 메서드에도 트랜잭션을 건다.
	@Transactional
	void registerPackagePrivate(Member member, boolean fail) {
		memberMapper.insert(member);
		auditMapper.insert(member.getEmail(), "JOIN");
		failIf(fail);
	}

	// "REQUIRES_NEW로 감사 기록 분리"
	@Transactional
	public void registerWithNewAudit(Member member, boolean fail) {
		memberMapper.insert(member);
		auditService.record(member.getEmail(), "JOIN");
		failIf(fail);
	}

	// "격리 수준 설정"
	@Transactional
	public String defaultIsolation() {
		return auditMapper.isolation();
	}

	@Transactional(isolation = Isolation.REPEATABLE_READ)
	public String repeatableRead() {
		return auditMapper.isolation();
	}

	// "읽기 전용 트랜잭션": PostgreSQL 은 읽기 전용 트랜잭션의 insert 를 거부한다.
	@Transactional(readOnly = true)
	public void registerReadOnly(Member member) {
		memberMapper.insert(member);
	}

	private void failIf(boolean fail) {
		if (fail) {
			throw new IllegalStateException("감사 기록 뒤 처리 실패");
		}
	}
}
