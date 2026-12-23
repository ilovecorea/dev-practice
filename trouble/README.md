# Java 서비스 트러블슈팅 실습

장애를 일부러 일으키는 Spring Boot 4.2 앱과, 장애를 재현하고 스레드 덤프, 힙 덤프, GC 로그, 패킷, Pinpoint 기록을 모으는 스크립트다. 앱은 Docker로 띄우고, 대외 기관 역할을 하는 가격 서버(`price-server/`)와 Oracle Database 19c를 함께 띄운다.

이 앱은 실습용이다. 장애를 일으키는 API(`/fault/*`)가 열려 있으므로 운영 환경에 그대로 쓰지 않는다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받는다.
- 8편 이후의 Oracle 실습에는 직접 빌드한 Oracle Database 19c 이미지 `oracle/database:19.3.0-ee` 가 필요하다. 이 이미지는 배포할 수 없으므로 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install)의 방법으로 각자 빌드한다.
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
- Oracle 컨테이너를 처음 띄우면 데이터베이스(SID `ORCLCDB`, PDB `ORCLPDB1`)를 만드느라 7분 안팎이 걸린다. `docker logs trouble-oracle` 에 `DATABASE IS READY TO USE!` 가 나오면 준비가 끝난 것이다. 메모리는 SGA 2048MB, PGA 512MB로 정했고, 컨테이너는 4GB로 제한했다.
- 준비가 끝나면 실습 사용자와 테이블을 한 번 만든다. `setup.sql` 은 거래 내역 1,200만 건을 넣으며 1분 안팎이 걸린다.

  ```bash
  docker exec -i trouble-oracle sqlplus -s / as sysdba < db/user.sql
  docker exec -i trouble-oracle sqlplus -s bank/bank@ORCLPDB1 < db/setup.sql
  docker exec -i trouble-oracle sqlplus -s bank/bank@ORCLPDB1 < db/apm.sql
  ```

- `SYS`, `SYSTEM` 의 비밀번호는 `compose.yaml` 의 `ORACLE_PWD` 값(`oracle`)이다. 실습용 값이므로 다른 곳에 쓰지 않는다.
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
