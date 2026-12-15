package com.example.demo;

import java.time.LocalDateTime;

// 응답 전용 레코드. 9편부터 created_at 열의 값(createdAt)도 돌려준다.
// 글에는 코드가 실리지 않아, 응답 JSON 의 필드에 맞춰 적었다.
public record MemberResponse(Long id, String name, String email, int age, LocalDateTime createdAt) {

	static MemberResponse from(Member member) {
		return new MemberResponse(member.getId(), member.getName(), member.getEmail(), member.getAge(),
				member.getCreatedAt());
	}
}
