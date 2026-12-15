# AA 산출물 실습

작은 수신 시스템을 대상으로 AA(애플리케이션 아키텍트)의 산출물을 작성하고, 개발 표준과 산출물 검사를 빌드에 연결한 예제다. 산출물 문서(`docs`), 검사 스크립트(`scripts`), 샘플 프로젝트(`deposit-app`), 동기 복제 검증 환경(`poc-sync-commit`)이 들어 있다. 파일은 시리즈 마지막 편까지 반영한 상태다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받는다.
- bash, awk, sed. 검사 스크립트는 macOS와 리눅스에서 실행된다.
- Docker. 동기 복제 검증 환경만 쓴다.

## 산출물 검사

아래 명령은 이 폴더(`aa`)에서 실행한다. 스크립트는 문제가 있으면 종료 코드 1을 돌려준다.

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | 단계별 산출물이 있는지 검사 | `scripts/check-deliverables.sh 분석 설계 구현` |
| 2 | 가용률을 허용 중단 시간으로 환산 | `scripts/availability.sh 99.9 99.95` |
| 3 | 비기능 요구사항 정의서 검사 | `scripts/check-nfr.sh` |
| 4 | 요구사항과 구현방안 대조 | `scripts/check-trace.sh` |
| 5 | 아키텍처 결정 기록(ADR) 검사 | `scripts/check-adr.sh` |
| 6 | 새 ADR 만들기 | `scripts/new-adr.sh <파일 이름> "<제목>"` |
| 7 | 개발 표준 금지 규칙 검사 | `scripts/check-standard.sh` |
| 8 | 공통 모듈 설계서와 코드 대조(먼저 빌드) | `scripts/check-common.sh` |
| 9 | 코드 리뷰 미조치 지적 검사 | `scripts/check-review.sh` |
| 10 | 아키텍처 검증 결과 보고서 검사 | `scripts/check-poc.sh` |
| 11 | 감리 시정 조치 계획서 검사 | `scripts/check-audit.sh` |

## 샘플 프로젝트 빌드

`deposit-app` 에는 Gradle(`build.gradle`)과 Maven(`pom.xml`) 설정이 함께 들어 있다. 어느 쪽으로 빌드해도 테스트 15건, PMD 검사, 산출물 검사(위 표의 1, 3, 4, 5, 8, 10, 11번)를 차례로 실행한다. 둘 가운데 하나를 골라 쓴다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 모든 검사를 포함해 빌드 | `./gradlew build` | `./mvnw verify` |
| 2 | 테스트만 실행 | `./gradlew test` | `./mvnw test` |
| 3 | PMD만 실행 | `./gradlew pmdMain` | `./mvnw pmd:check` |
| 4 | 실행 파일 만들기 | `./gradlew bootJar` | `./mvnw package -DskipTests` |

Maven으로 빌드한 뒤 `scripts/check-common.sh` 를 따로 실행할 때는 클래스 폴더를 알려 준다.

```bash
CLASSES=deposit-app/target/classes scripts/check-common.sh
```

앱을 띄워 출금 요청을 보내는 명령은 아래와 같다. Maven으로 만들었으면 `build/libs` 대신 `target` 의 jar를 쓴다.

```bash
cd deposit-app
java -jar build/libs/deposit-app-0.1.0.jar --server.port=18085 > app.log 2>&1 &
curl -s -i -X POST localhost:18085/accounts/1101234567890/withdraw -H 'Content-Type: application/json' -d '{"amount":30000}'
```

## 동기 복제 검증

`poc-sync-commit` 은 PostgreSQL 주 DB와 대기 DB를 동기 복제로 띄우고, 대기 DB 쪽 회선에 지연을 넣어 처리량과 응답 시간을 측정한다. JDBC 드라이버는 저장소에 넣지 않았으므로 먼저 받는다.

```bash
cd poc-sync-commit
mkdir -p lib
curl -sSfL -o lib/postgresql-42.7.15.jar https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar
docker compose -p aa-poc up -d --build
docker compose -p aa-poc exec -T primary psql -U postgres -c "ALTER SYSTEM SET synchronous_standby_names = 'standby1';" -c "SELECT pg_reload_conf();"
./run-all.sh
docker compose -p aa-poc down -v
```

`./run-all.sh` 는 지연 0, 10, 30, 50ms와 연결 수 조건마다 측정을 세 번씩, 모두 18회 실행하므로 12분쯤 걸린다. 결과는 `results.txt` 에 덮어쓴다. 함께 들어 있는 `results.txt` 는 측정했던 결과다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `docs/deliverables.csv` | 산출물 목록. 산출물 ID, 단계, 작성자, 검토자, 파일 위치 |
| 2 | `docs/01-analysis` | 비기능 요구사항 정의서 |
| 3 | `docs/02-design` | 아키텍처 정의서, ADR, 검증 결과 보고서, 개발 표준 가이드, 공통 모듈 설계서, 감리 시정 조치 계획서 |
| 4 | `docs/03-build` | 코드 리뷰 결과 |
| 5 | `scripts` | 산출물 검사 스크립트 |
| 6 | `deposit-app` | 입출금 샘플 프로젝트, ArchUnit 테스트, PMD 규칙 |
| 7 | `poc-sync-commit` | 동기 복제 검증 환경(Docker Compose), 부하 프로그램, 측정 결과 |

`docs/04-test`, `docs/05-cutover` 는 시험과 전환 단계 산출물을 둘 빈 폴더다. 그래서 `scripts/check-deliverables.sh` 를 단계 없이 실행하면 그 단계의 산출물이 없다고 나온다.
