// 12편 "매퍼 테스트 작성": MyBatis 관련 빈만 띄우고 실제 PostgreSQL 컨테이너에 SQL 을 실행한다.
// 테스트마다 트랜잭션을 롤백하므로 앞 테스트의 데이터가 남지 않는다.
package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@MybatisTest
@Import(TestcontainersConfiguration.class)
class MemberMapperTest {

	@Autowired
	MemberMapper memberMapper;

	@Test
	void 저장하면_id와_생성_시각이_채워진다() {
		Member member = new Member("홍길동", "hong@example.com", 30);

		memberMapper.insert(member);

		Member found = memberMapper.findById(member.getId()).orElseThrow();
		assertThat(found.getName()).isEqualTo("홍길동");
		assertThat(found.getCreatedAt()).isNotNull();
	}

	@Test
	void 조건이_있는_것만_where에_들어간다() {
		memberMapper.insert(new Member("홍길동", "hong@example.com", 30));
		memberMapper.insert(new Member("김철수", "kim@example.com", 25));
		memberMapper.insert(new Member("이영희", "lee@example.com", 41));

		List<Member> all = memberMapper.search(null, null);
		List<Member> over30 = memberMapper.search(null, 30);

		assertThat(all).hasSize(3);
		assertThat(over30).extracting(Member::getName).containsExactly("홍길동", "이영희");
	}

	@Test
	void 앞_테스트의_데이터는_롤백되어_남지_않는다() {
		assertThat(memberMapper.count()).isZero();
	}
}
