package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// 10편 "REQUIRES_NEW로 감사 기록 분리": 호출한 쪽의 트랜잭션을 잠시 멈추고, 새 트랜잭션(새 커넥션)에서 기록한다.
// 그래서 호출한 쪽이 롤백해도 감사 기록은 커밋된 채 남는다.
@Service
public class AuditService {

	private final AuditMapper auditMapper;

	public AuditService(AuditMapper auditMapper) {
		this.auditMapper = auditMapper;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void record(String email, String action) {
		auditMapper.insert(email, action);
	}
}
