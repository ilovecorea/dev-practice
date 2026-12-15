package com.example.demo;

// 엔티티를 그대로 응답하지 않고, 응답 전용 레코드로 바꿔 돌려준다.
public record MemberResponse(Long id, String name, String email, int age) {

	static MemberResponse from(Member member) {
		return new MemberResponse(member.getId(), member.getName(), member.getEmail(), member.getAge());
	}
}
