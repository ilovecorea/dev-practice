# Spring Boot 실습 초급

Spring Boot 4.2.0과 Java 25로 만든 초급 12편의 예제입니다. 편마다 독립된 Spring Boot 프로젝트이고, 루트에서 한 번에 빌드합니다. 테스트는 글에서 실행한 요청, 로그, 시작 실패 메시지를 확인합니다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받습니다.
- Docker. 8~10편과 12편의 테스트가 Testcontainers로 `postgres:18-alpine` 컨테이너를 띄웁니다.

Docker 소켓이 `/var/run/docker.sock` 에 없는 환경(예: OrbStack)에서는 `DOCKER_HOST` 로 소켓 위치를 알려 줍니다.

```bash
export DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock
```

## 실행

Gradle(`build.gradle`)과 Maven(`pom.xml`) 설정이 함께 들어 있고, 어느 쪽으로 실행해도 같은 테스트 116건이 실행됩니다. 둘 가운데 하나를 골라 씁니다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 전체 빌드와 테스트 | `./gradlew build` | `./mvnw verify` |
| 2 | 한 편만 테스트 | `./gradlew :ch06-rest:test` | `./mvnw -pl ch06-rest test` |
| 3 | 한 편의 앱 실행(8080 포트) | `./gradlew :ch02-first-project:bootRun` | `./mvnw -pl ch02-first-project spring-boot:run` |
| 4 | 한 편의 실행 jar 만들기 | `./gradlew :ch02-first-project:bootJar` | `./mvnw -pl ch02-first-project package` |

실행 jar는 글과 같은 이름(`demo-0.0.1-SNAPSHOT.jar`)으로 Gradle은 `chNN-*/build/libs/`, Maven은 `chNN-*/target/` 에 생깁니다.

## 폴더

| 순번 | 폴더 | 내용 | 테스트에 쓰는 DB |
| --- | --- | --- | --- |
| 1 | `ch01-version` | Initializr로 만든 프로젝트, Spring Boot와 Spring Framework 버전 확인 | 없음 |
| 2 | `ch02-first-project` | `GET /hello`, plain jar 끄기 | 없음 |
| 3 | `ch03-bean` | 빈 등록, 의존성 주입, `@Primary`, `@Qualifier`, `@Fallback`, 스코프, 생명주기, `BeanRegistrar` | 없음 |
| 4 | `ch04-auto-config` | 조건 평가 보고서, Jackson 커스터마이저, 자동 구성 제외, Flyway 스타터, 직접 만든 자동 구성 | H2 |
| 5 | `ch05-config` | 설정 소스의 우선순위, `@ConfigurationProperties`, 검증, 프로필, 프로필 그룹 | 없음 |
| 6 | `ch06-rest` | 회원 REST API, 입력 검증, API 버전 관리, Jackson 3의 기본값 | 없음 |
| 7 | `ch07-error` | 기본 오류 응답, ProblemDetail, 예외 처리기, `messages.properties` | 없음 |
| 8 | `ch08-jpa` | Spring Data JPA, `ddl-auto`, 시퀀스, `open-in-view` | PostgreSQL |
| 9 | `ch09-mybatis` | MyBatis 매퍼, 동적 SQL, `#{}` 와 `${}` | PostgreSQL |
| 10 | `ch10-transaction` | `@Transactional`, 롤백 규칙, 자기 호출, 전파, 커넥션 풀, 격리 수준, 읽기 전용 | PostgreSQL |
| 11 | `ch11-logging` | 로그 형식, MDC 요청 ID, 로그 파일 보관, 구조화 로그, `logback-spring.xml` | 없음 |
| 12 | `ch12-test` | `@WebMvcTest`, `@MybatisTest`, Testcontainers, `RestTestClient` | PostgreSQL |
| 13 | `versions` | 2.7.18, 3.5.16과 비교한 예제. 루트 빌드에 들어가지 않습니다 | 없음 |

글에서 일부러 실패시킨 예제 가운데 테스트로 확인하기 어려운 것은 빌드 밖에 둡니다. `ch12-test/errors/NoMockTest.java` 는 파일 맨 위 주석의 방법으로 실행합니다.

## 8~10편, 12편의 앱 실행

테스트는 Testcontainers가 띄운 컨테이너를 쓰지만, 앱을 직접 실행할 때는 글과 같이 PostgreSQL 컨테이너를 띄우고 데이터베이스를 만듭니다. 사용자와 비밀번호(`app`)는 실습용 컨테이너에만 쓰는 값입니다.

```bash
docker run -d --name spring-pg \
  -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=member \
  -p 5432:5432 -v spring-pg:/var/lib/postgresql \
  postgres:18-alpine
docker exec spring-pg psql -U app -d member -c "create database mybatis42;"
docker exec spring-pg psql -U app -d member -c "create database tx42;"
```

8편의 앱은 테이블을 만들지 않으므로, 처음 실행할 때 `--spring.jpa.hibernate.ddl-auto=create` 를 붙입니다.

```bash
./gradlew :ch08-jpa:bootRun --args='--spring.jpa.hibernate.ddl-auto=create --spring.jpa.show-sql=true'
```

## 11편의 앱 실행

11편의 마지막 절에서 만드는 `logback-spring.xml` 은 `ch11-logging/src/test/resources` 에 있습니다. 이 파일이 있으면 `logging.file.name` 같은 로그 속성이 적용되지 않으므로, 테스트에만 쓰고 jar에는 넣지 않았습니다. 글 앞쪽의 로그 파일과 구조화 로그 실습은 jar를 만들어 글의 명령대로 실행합니다.

```bash
./gradlew :ch11-logging:bootJar
cd ch11-logging
java -jar build/libs/demo-0.0.1-SNAPSHOT.jar --server.port=18080
```

프로필별 설정 실습은 `src/test/resources/logback-spring.xml` 을 `src/main/resources` 로 복사한 뒤 jar를 다시 만들어 실행합니다.

```bash
cp ch11-logging/src/test/resources/logback-spring.xml ch11-logging/src/main/resources/
./gradlew :ch11-logging:bootJar
```

## 5편의 secret.properties

`ch05-config` 는 실행 폴더에 `secret.properties` 가 있으면 가져옵니다. `secret.properties.example` 을 `secret.properties` 로 복사해 값을 고칩니다. `secret.properties` 는 저장소에 넣지 않습니다.

```bash
cp ch05-config/secret.properties.example ch05-config/secret.properties
```

## 버전 비교 예제

`versions/boot-2.7`, `versions/boot-3.5` 는 5~7편의 코드를 Spring Boot 2.7.18, 3.5.16으로 빌드해 "버전별 차이" 절의 결과를 확인합니다. JDK 17이 필요합니다.

```bash
cd versions/boot-2.7
JAVA_HOME=<JDK 17 경로> ../../mvnw verify
```
