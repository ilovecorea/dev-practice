package com.example.demo;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Configuration;

// shop.cache.ignore-errors=true 이면 캐시 오류를 WARN 로그로만 남기고 DB 를 조회한다.
// 이 설정이 없으면 Redis 가 멈췄을 때 캐시를 쓰는 조회가 모두 500 오류로 실패한다.
@Configuration
@ConditionalOnProperty(name = "shop.cache.ignore-errors", havingValue = "true")
public class CacheErrorConfig implements CachingConfigurer {

	@Override
	public CacheErrorHandler errorHandler() {
		return new LoggingCacheErrorHandler();
	}
}
