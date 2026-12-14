# Java 서비스 트러블슈팅 실습

장애를 일부러 일으키는 Spring Boot 4.2 앱과, 장애를 재현하고 스레드 덤프, 힙 덤프, GC 로그, 패킷, Pinpoint 기록을 모으는 스크립트다. 앱은 Docker로 띄우고, 대외 기관 역할을 하는 가격 서버(`price-server/`)와 Oracle Database Free를 함께 띄운다.

이 앱은 실습용이다. 장애를 일으키는 API(`/fault/*`)가 열려 있으므로 운영 환경에 그대로 쓰지 않는다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받는다.
- Docker와 Docker Compose
- `curl`, `python3`

## 빌드

Gradle(`build.gradle`)과 Maven(`pom.xml`) 설정이 함께 들어 있고, 둘 다 같은 라이브러리로 실행할 수 있는 jar를 만든다. 둘 가운데 하나를 골라 쓴다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 빌드 | `./gradlew build` | `./mvnw verify` |
| 2 | 만들어지는 jar | `build/libs/trouble-practice-0.1.0.jar` | `target/trouble-practice-0.1.0.jar` |

`Dockerfile` 과 `Dockerfile.pinpoint` 는 Gradle이 만든 `build/libs/trouble-practice-0.1.0.jar` 를 복사한다. Maven으로 빌드했으면 이미지를 만들기 전에 jar를 그 자리로 복사한다.

```bash
mkdir -p build/libs && cp target/trouble-practice-0.1.0.jar build/libs/
```

## 실행

| 순번 | 구성 | 명령 |
| --- | --- | --- |
| 1 | 앱(H2)과 가격 서버 | `docker compose up -d --build` |
| 2 | 앱, 가격 서버, Oracle | `docker compose -f compose.yaml -f compose.oracle.yaml --profile oracle up -d --build` |
| 3 | 2번에 Pinpoint 에이전트 연결 | `docker compose -f compose.yaml -f compose.oracle.yaml -f compose.pinpoint.yaml --profile oracle up -d --build` |
| 4 | Pinpoint 서버 | `cd pinpoint && docker compose up -d` |

- 앱은 `localhost:8090`, 가격 서버는 `localhost:9090`, Oracle은 `localhost:1531`, Pinpoint 웹은 `localhost:18088` 에서 열린다.
- Oracle의 실습 테이블은 처음 한 번 만든다: `docker exec -i trouble-oracle sqlplus -s bank/bank@FREEPDB1 < db/setup.sql`, 같은 방법으로 `db/apm.sql`
- Pinpoint를 쓰려면 Pinpoint 서버를 먼저 띄우고, 웹에서 서비스 `trouble-practice` 를 만든 뒤 3번으로 앱을 띄운다.

## 폴더

| 순번 | 위치 | 내용 |
| --- | --- | --- |
| 1 | `src/` | 실습 앱 |
| 2 | `price-server/` | 응답을 늦추거나 멈출 수 있는 가격 서버(대외 기관 역할) |
| 3 | `db/` | Oracle 실습 스키마와 진단 SQL |
| 4 | `pinpoint/` | Pinpoint 서버 구성 |
| 5 | `evidence/<편>/` | 편마다 장애를 재현하고 자료를 모으는 스크립트. 실행하면 결과도 이 폴더에 남는다 |
| 6 | `collect.sh`, `load.sh`, `summarize.sh` 등 | 자료 수집, 부하, 덤프 요약 스크립트 |

스크립트는 모두 이 폴더에서 실행한다. 덤프, 로그, 재현 결과(`dumps/`, `logs/`, `evidence/` 의 결과 파일)는 실행할 때 만들어지며 저장소에는 넣지 않았다.
