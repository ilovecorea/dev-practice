// 2.7 에서 기본 DB 빈을 직접 만드는 조각(원고 11편 "버전별 차이"). 2.7 의 @Bean 에는 defaultCandidate 속성이 없어
// 회계 DB 빈을 만들면 기본 데이터소스 자동 구성이 동작하지 않으므로, 기본 DB 빈에 @Primary 를 붙여 직접 만든다.

	@Primary
	@Bean
	@ConfigurationProperties("spring.datasource")
	DataSourceProperties dataSourceProperties() {
		return new DataSourceProperties();
	}

	@Primary
	@Bean
	HikariDataSource dataSource(DataSourceProperties properties) {
		return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
	}

	@Primary
	@Bean
	JdbcTransactionManager transactionManager(DataSource dataSource) {
		return new JdbcTransactionManager(dataSource);
	}
