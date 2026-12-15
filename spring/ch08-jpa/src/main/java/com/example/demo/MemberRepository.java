package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// 8편 "리포지토리와 쿼리 메서드": 메서드 이름으로 조회 SQL 이 만들어진다.
public interface MemberRepository extends JpaRepository<Member, Long> {

	// where email = ?
	Optional<Member> findByEmail(String email);

	// where age >= ? order by age desc
	List<Member> findByAgeGreaterThanEqualOrderByAgeDesc(int age);
}
