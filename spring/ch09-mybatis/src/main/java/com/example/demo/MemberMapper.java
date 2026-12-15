package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

// 9편 "매퍼 인터페이스": 메서드마다 실행할 SQL 은 resources/mapper/MemberMapper.xml 에 있다.
// 짧은 SQL 은 count() 처럼 어노테이션으로 적을 수 있다.
@Mapper
public interface MemberMapper {

	int insert(Member member);

	Optional<Member> findById(Long id);

	List<Member> search(@Param("name") String name, @Param("minAge") Integer minAge);

	// "#{}와 ${}의 차이": ${} 로 값을 SQL 문자열에 그대로 붙이는 잘못된 예
	List<Member> searchUnsafe(@Param("name") String name);

	@Select("select count(*) from member")
	long count();
}
