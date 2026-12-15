# Spring Boot 실습 중급

Spring Boot 실습 중급 12편의 실습 코드입니다. 편마다 독립된 프로젝트 하나가 있고, 루트에서 Gradle 또는 Maven 으로 12개를 한 번에 빌드하고 테스트합니다.

## 준비물

- JDK 25
- Docker: 테스트가 Testcontainers 로 PostgreSQL, Redis, Keycloak, Kafka 컨테이너를 띄웁니다. 처음 실행할 때는 이미지를 받느라 시간이 더 걸립니다.

Gradle 과 Maven 은 설치하지 않아도 됩니다. 루트의 Wrapper(`gradlew`, `mvnw`)가 필요한 버전을 받습니다.

## 실행 명령

| 할 일 | Gradle | Maven |
| --- | --- | --- |
| 전체 빌드와 테스트 | `./gradlew build` | `./mvnw verify` |
| 한 편만 테스트 | `./gradlew :ch04-cache:test` | `./mvnw -pl ch04-cache verify` |
| 실행 jar 만들기 | `./gradlew :ch09-batch:bootJar` | `./mvnw -pl ch09-batch package` |
| 앱 실행 | `./gradlew :ch05-http-client:bootRun --args='--spring.profiles.active=api'` | `./mvnw -pl ch05-http-client spring-boot:run -Dspring-boot.run.profiles=api` |

테스트는 고정 포트를 쓰지 않으므로 다른 앱이 8080 같은 포트를 쓰고 있어도 실행됩니다. 앱을 직접 실행할 때는 아래 표의 외부 서비스를 먼저 띄웁니다. 접속 주소와 계정은 각 폴더의 `src/main/resources/application.yaml` 에 있고, 실습용 값입니다.

## 폴더 구성

| 폴더 | 주제 | 앱을 직접 실행할 때 필요한 서비스 |
| --- | --- | --- |
| `ch01-security` | Spring Security 기본 | PostgreSQL(`security42` DB) |
| `ch02-oauth2` | OAuth2 로그인과 리소스 서버 | Keycloak(8180 포트, `kc/member-realm.json` 가져오기) |
| `ch03-session` | Redis 세션 | Redis |
| `ch04-cache` | Redis 캐시 | PostgreSQL(`shop` DB), Redis |
| `ch05-http-client` | RestClient 와 HTTP 인터페이스 | 같은 앱을 `api` 프로필로 하나 더 실행 |
| `ch06-resilience` | 재시도와 동시 호출 제한 | 같은 앱을 `api` 프로필로 하나 더 실행 |
| `ch07-scheduling` | 스케줄링과 비동기 실행 | 없음 |
| `ch08-kafka` | Kafka 메시징 | Kafka(9092 포트) |
| `ch09-batch` | Spring Batch 기초 | PostgreSQL(`batch` DB) |
| `ch10-batch-ops` | 배치 재시작, 건너뛰기, 재시도 | PostgreSQL(`batch` DB) |
| `ch11-multi-datasource` | 다중 데이터소스 | PostgreSQL(`shop`, `ledger` DB) |
| `ch12-flyway` | Flyway 마이그레이션 | PostgreSQL(`flyway12` DB) |
| `versions` | 3.5, 2.7 비교 코드 조각 | 빌드에 넣지 않음 |

PostgreSQL 은 아래 명령으로 띄운 뒤, 폴더마다 필요한 DB 를 `create database` 로 만듭니다.

```bash
docker run -d --name spring-pg -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=shop -p 5432:5432 postgres:18-alpine
docker exec spring-pg psql -U app -d postgres -c "create database batch"
```

Redis, Keycloak, Kafka 는 아래 명령으로 띄웁니다. Keycloak 명령은 `ch02-oauth2` 폴더에서 실행합니다.

```bash
docker run -d --name spring-redis -p 127.0.0.1:6379:6379 redis:8.4
docker run -d --name member-kc -p 127.0.0.1:8180:8080 \
  -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin \
  -v "$PWD/kc:/opt/keycloak/data/import:ro" \
  quay.io/keycloak/keycloak:26.8.2 start-dev --import-realm
docker run -d --name spring-kafka -p 9092:9092 apache/kafka:4.4.0
```
