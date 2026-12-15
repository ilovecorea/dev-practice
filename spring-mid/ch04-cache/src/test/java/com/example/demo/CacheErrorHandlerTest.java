package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

// 원고의 "Redis 장애" 절: 캐시 오류 처리기를 켜면 Redis 가 멈춰도 DB 에서 조회한다.
// Redis 컨테이너를 멈추므로 다른 테스트와 컨테이너를 함께 쓰지 않는다.
@SpringBootTest(properties = "shop.cache.ignore-errors=true")
@Testcontainers
class CacheErrorHandlerTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

	@Container
	@ServiceConnection(name = "redis")
	static GenericContainer<?> redis = new GenericContainer<>("redis:8.4").withExposedPorts(6379);

	@Autowired
	ProductService service;

	@Test
	void Redis가_멈춰도_오류_처리기가_있으면_DB에서_조회한다() {
		assertThat(service.find(1L).name()).isEqualTo("노트북");

		redis.stop();

		assertThat(service.find(1L).name()).isEqualTo("노트북");
	}
}
