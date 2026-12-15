package com.example.demo;

import java.time.Duration;

import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

// 기본 직렬화(Java 직렬화) 대신 JSON 으로 저장하고, 모든 캐시의 만료 시간을 10분으로 정한다.
// JSON 에는 클래스 이름(@class)이 함께 저장되므로, 역직렬화할 수 있는 클래스를 com.example.demo 패키지로 제한한다.
@Configuration
public class CacheConfig {

	@Bean
	RedisCacheConfiguration cacheConfiguration() {
		GenericJacksonJsonRedisSerializer serializer = GenericJacksonJsonRedisSerializer.builder()
			.enableDefaultTyping(BasicPolymorphicTypeValidator.builder()
				.allowIfSubType("com.example.demo.")
				.build())
			.build();
		return RedisCacheConfiguration.defaultCacheConfig()
			.entryTtl(Duration.ofMinutes(10))
			.serializeValuesWith(SerializationPair.fromSerializer(serializer));
	}

	// 잠금을 쓰는 RedisCacheWriter 로 바꿔 sync = true 가 동작하게 하고, productSync 캐시만 만료 시간을 1분으로 정한다.
	// 잠금은 캐시 항목이 아니라 캐시 단위로 걸리며, 이 설정은 캐시 매니저 전체에 적용된다.
	@Bean
	RedisCacheManagerBuilderCustomizer cacheCustomizer(RedisConnectionFactory connectionFactory,
			RedisCacheConfiguration cacheConfiguration) {
		return (builder) -> builder
			.cacheWriter(RedisCacheWriter.lockingRedisCacheWriter(connectionFactory))
			.withCacheConfiguration("productSync", cacheConfiguration.entryTtl(Duration.ofMinutes(1)));
	}
}
