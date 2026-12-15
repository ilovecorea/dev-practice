# 버전별 차이 코드 조각

각 편의 "버전별 차이" 절에 실린 Spring Boot 3.5, 2.7 코드 조각입니다. 클래스 전체가 아니라 바뀌는 부분만 있으므로 그대로는 컴파일되지 않고, 루트의 Gradle, Maven 빌드와 CI 에도 들어가지 않습니다. 해당 버전의 프로젝트에 옮겨 붙여 확인합니다.

| 폴더 | 파일 | 버전 | 내용 |
| --- | --- | --- | --- |
| `ch01-security` | `AndChainingSecurity-2.7.java` | 2.7 | `and()` 로 잇는 이전 보안 설정 |
| `ch02-oauth2` | `WebSecurityWithPkce-3.5-2.7.java` | 3.5, 2.7 | 비밀값이 있는 클라이언트에서 PKCE 켜기 |
| `ch05-http-client` | `ExchangeRateClientProxy-3.5.java` | 3.5 | HTTP 인터페이스 프록시 직접 생성 |
| `ch06-resilience` | `RateServiceSpringRetry-3.5.java` | 3.5 | Spring Retry 의 `@Retryable` |
| `ch11-multi-datasource` | `PrimaryDataSourceConfig-2.7.java` | 2.7 | 기본 DB 빈을 `@Primary` 로 직접 구성 |
