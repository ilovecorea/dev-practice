package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

// GenericContainer 에는 어떤 서비스인지 정보가 없으므로 @ServiceConnection(name = "redis") 로 서비스 이름을 정한다.
@SpringBootTest
@Testcontainers
class RedisSessionTest {

	@Container
	@ServiceConnection(name = "redis")
	static GenericContainer<?> redis = new GenericContainer<>("redis:8.4").withExposedPorts(6379);

	@Autowired
	RedisIndexedSessionRepository sessions;

	@Test
	void 세션_속성은_Redis에_저장했다가_다시_읽을_수_있다() {
		var session = sessions.createSession();
		session.setAttribute("lastItem", new CartItem("book", 1));
		sessions.save(session);

		var found = sessions.findById(session.getId());

		assertThat(found.<CartItem>getAttribute("lastItem").getName()).isEqualTo("book");
	}

	@Test
	void 사용자_이름으로_세션을_찾는다() {
		var session = sessions.createSession();
		session.setAttribute(FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME, "hong");
		sessions.save(session);

		assertThat(sessions.findByPrincipalName("hong")).containsKey(session.getId());
	}
}
