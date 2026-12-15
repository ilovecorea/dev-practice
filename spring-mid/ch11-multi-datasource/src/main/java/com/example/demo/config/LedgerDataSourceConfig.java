package com.example.demo.config;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.JdbcTransactionManager;

// 회계 DB 의 빈 네 개. 모두 @Qualifier("ledger") 와 @Bean(defaultCandidate = false) 를 붙였다.
// defaultCandidate = false 를 빼면 Spring Boot 가 기본 dataSource 를 만들지 않아 모든 SQL 이 회계 DB 로 간다.
// 원고 "url 바인딩 오류" 절의 첫 구성(HikariDataSource 에 바로 바인딩)은 jdbcUrl 이 비어 실패하므로 넣지 않았다.
@Configuration(proxyBeanMethods = false)
public class LedgerDataSourceConfig {

	@Qualifier("ledger")
	@Bean(defaultCandidate = false)
	@ConfigurationProperties("app.datasource.ledger")
	DataSourceProperties ledgerDataSourceProperties() {
		return new DataSourceProperties();
	}

	@Qualifier("ledger")
	@Bean(defaultCandidate = false)
	@ConfigurationProperties("app.datasource.ledger.hikari")
	HikariDataSource ledgerDataSource(@Qualifier("ledger") DataSourceProperties properties) {
		return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
	}

	@Qualifier("ledger")
	@Bean(defaultCandidate = false)
	JdbcClient ledgerJdbcClient(@Qualifier("ledger") DataSource dataSource) {
		return JdbcClient.create(dataSource);
	}

	@Qualifier("ledger")
	@Bean(defaultCandidate = false)
	JdbcTransactionManager ledgerTransactionManager(@Qualifier("ledger") DataSource dataSource) {
		return new JdbcTransactionManager(dataSource);
	}
}
