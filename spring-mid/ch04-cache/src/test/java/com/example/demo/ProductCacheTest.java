package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

// Testcontainers 로 PostgreSQL 과 Redis 를 함께 띄워 캐시 저장과 갱신을 실제 Redis 에서 확인한다.
// 앞의 두 테스트는 원고에 실린 테스트이고, 나머지는 원고의 curl 실습을 테스트로 옮긴 것이다.
//
// 주의: Spring Data Redis 4.2 의 RedisCacheWriter 는 기본으로 캐시 저장(put)을 비동기로 보낸다
// (RedisCacheWriterConfigurer.immediateWrites() 로 바꿀 수 있다). 그래서 메서드가 끝난 직후에 캐시를 읽으면
// 값이 아직 없을 수 있다. 원고의 테스트를 그대로 두면 가끔 실패하므로, 저장이 끝날 때까지 기다리는 줄을 넣었다.
@SpringBootTest
@Testcontainers
class ProductCacheTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

	@Container
	@ServiceConnection(name = "redis")
	static GenericContainer<?> redis = new GenericContainer<>("redis:8.4").withExposedPorts(6379);

	@Autowired
	ProductService service;

	@Autowired
	ProductRepository repository;

	@Autowired
	CacheManager cacheManager;

	@Autowired
	JdbcClient jdbc;

	@Test
	void 두_번째_조회는_DB를_거치지_않는다() {
		int before = repository.queryCount();

		service.find(2L);
		awaitCached("product", 2L);
		service.find(2L);

		assertThat(repository.queryCount() - before).isEqualTo(1);
	}

	@Test
	void 가격을_바꾸면_캐시도_바뀐다() {
		service.changePrice(1L, 1200000);

		await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
			Product cached = cacheManager.getCache("product").get(1L, Product.class);

			assertThat(cached.price()).isEqualTo(1200000);
		});
	}

	// 비동기로 보낸 캐시 저장이 Redis 에 반영될 때까지 기다린다.
	void awaitCached(String cacheName, Long id) {
		await().atMost(Duration.ofSeconds(5))
			.until(() -> cacheManager.getCache(cacheName).get(id) != null);
	}

	@Test
	void Redis에는_클래스_이름을_담은_JSON이_10분_만료로_저장된다() throws Exception {
		service.find(2L);
		awaitCached("product", 2L);

		String json = redis.execInContainer("redis-cli", "get", "product::2").getStdout().trim();
		long ttl = Long.parseLong(redis.execInContainer("redis-cli", "ttl", "product::2").getStdout().trim());

		assertThat(json).isEqualTo("{\"@class\":\"com.example.demo.Product\",\"id\":2,\"name\":\"마우스\",\"price\":30000}");
		assertThat(ttl).isBetween(590L, 600L);
		// 원고의 첫 테스트가 빈 캐시에서 시작하도록 지운다.
		service.evict(2L);
	}

	@Test
	void SQL로_DB를_바꾸면_캐시를_지울_때까지_이전_값이_조회된다() {
		jdbc.sql("insert into product (id, name, price) values (3, '키보드', 50000) on conflict (id) do nothing").update();
		assertThat(service.find(3L).price()).isEqualTo(50000);
		awaitCached("product", 3L);

		jdbc.sql("update product set price = 45000 where id = 3").update();
		assertThat(service.find(3L).price()).isEqualTo(50000);

		service.evict(3L);
		assertThat(service.find(3L).price()).isEqualTo(45000);
	}

	@Test
	void 같은_클래스_안의_호출은_캐시를_거치지_않는다() {
		int before = repository.queryCount();

		for (int i = 0; i < 3; i++) {
			service.findInternally(2L);
		}

		assertThat(repository.queryCount() - before).isEqualTo(3);
	}

	@Test
	void 잠금_RedisCacheWriter와_sync는_동시_조회_20건을_DB_조회_1건으로_줄인다() throws Exception {
		cacheManager.getCache("productSync").evict(2L);
		int before = repository.queryCount();

		List<Callable<Product>> calls = new ArrayList<>();
		for (int i = 0; i < 20; i++) {
			calls.add(() -> service.findSync(2L));
		}
		try (var executor = Executors.newFixedThreadPool(20)) {
			for (var future : executor.invokeAll(calls)) {
				assertThat(future.get().name()).isEqualTo("마우스");
			}
		}

		assertThat(repository.queryCount() - before).isEqualTo(1);
	}
}
