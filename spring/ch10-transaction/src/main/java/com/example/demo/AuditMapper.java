package com.example.demo;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

// 10편: 감사 기록(member_audit)을 남기고, 건수와 격리 수준을 조회하는 매퍼
@Mapper
public interface AuditMapper {

	@Insert("insert into member_audit (email, action) values (#{email}, #{action})")
	int insert(String email, String action);

	@Select("select count(*) from member_audit")
	long count();

	// 지금 트랜잭션의 격리 수준(PostgreSQL)
	@Select("show transaction_isolation")
	String isolation();

	// 실습을 처음 상태로 되돌린다.
	@Update("truncate member, member_audit")
	void reset();
}
