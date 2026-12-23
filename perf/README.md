# 성능 테스트와 튜닝 실습

계좌 잔액 조회, 거래 내역 조회, 이체 API를 가진 작은 Spring Boot 앱(Spring Boot 4.2, Java 25)과 Oracle Database 19c Enterprise Edition을 Docker로 띄우고, nGrinder로 부하를 걸어 TPS와 응답 시간을 확인하는 실습 코드다. 자원 지표를 기록하는 스크립트, JDBC와 배치 측정 프로그램, 용량 산정과 최종 테스트 스크립트가 함께 들어 있다.

이 구성은 실습용이다. DB 사용자 비밀번호, nGrinder와 Pinpoint의 관리자 비밀번호는 공개된 값이므로 운영 환경에 그대로 쓰지 않는다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받는다.
- Docker와 Docker Compose. Oracle은 CPU 2개, 메모리 4GB로 제한해 띄우므로 Docker에 메모리를 7GB 이상 준다.
- Oracle Database 19c 컨테이너 이미지 `oracle/database:19.3.0-ee`. Oracle이 배포하지 않으므로 Oracle의 [docker-images](https://github.com/oracle/docker-images) 저장소로 직접 빌드한다. 빌드 방법은 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install)에 있다. 이 이미지는 OTN 라이선스에 따라 개발, 시험, 시제품 제작, 시연 용도로만 쓴다.
- `curl`, `python3`(테스트 결과를 읽는 스크립트에서 쓴다)

## 빌드

Gradle(`build.gradle`)과 Maven(`pom.xml`) 설정이 함께 들어 있고, 어느 쪽으로 빌드해도 같은 jar가 만들어진다. 둘 가운데 하나를 골라 쓴다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 앱 빌드 | `./gradlew build` | `./mvnw verify` |
| 2 | JDBC 드라이버 복사(7, 8편 측정 프로그램용) | `./gradlew copyJdbc` | `./mvnw package` 할 때 함께 복사 |

| 순번 | 결과 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 실행할 jar | `build/libs/perf-practice-0.1.0.jar` | `target/perf-practice-0.1.0.jar` |
| 2 | JDBC 드라이버 | `build/jdbc/ojdbc17.jar` | `target/jdbc/ojdbc17.jar` |

앱 이미지(`Dockerfile`)는 Gradle의 결과 위치 `build/libs/` 에서 jar를 가져간다. Maven으로 빌드했으면 이미지를 만들기 전에 jar를 그 위치로 복사한다.

```bash
mkdir -p build/libs && cp target/perf-practice-0.1.0.jar build/libs/
```

## 실행 준비

Oracle 관리자 비밀번호 파일 `oracle_pwd.txt` 는 저장소에 넣지 않으므로 처음 한 번 만든다. 예제 값은 `oracle_pwd.txt.example` 에 있다.

```bash
(umask 077; cp oracle_pwd.txt.example oracle_pwd.txt)
```

DB를 띄우고 실습 사용자와 계좌 10만 개를 만든다.

```bash
docker compose up -d oracle
docker compose ps        # perf-oracle 이 healthy 가 될 때까지 기다린다(처음에는 DB를 만드느라 약 7분 걸린다)
docker exec -i perf-oracle sqlplus -s / as sysdba < db/01_create_user.sql
docker exec -i perf-oracle sqlplus -s perf/perf123@//localhost:1521/ORCLPDB1 < db/02_schema.sql
```

앱을 띄우고 한 번씩 호출해 본다.

```bash
./gradlew -q bootJar
docker compose up -d --build app
curl -s localhost:8085/accounts/A000000001; echo
```

nGrinder는 앱과 따로 띄운다. 앱의 compose 파일이 만든 네트워크 `perf-practice_default` 에 붙으므로 앱을 먼저 띄운다.

```bash
cd ngrinder && docker compose up -d
```

웹 화면은 `http://localhost:18086` 이고, 관리자 계정은 `admin`, 비밀번호는 `admin` 이다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `src/main` | 잔액 조회, 거래 내역 조회, 이체 API |
| 2 | `db` | 사용자와 테이블 생성, 실습 데이터, 테스트 전 초기화, 실행 계획과 SQL 통계 확인 SQL |
| 3 | `ngrinder` | nGrinder compose 파일, 부하 스크립트(`*.groovy`), 응답 시간 파일로 백분위와 구간별 TPS를 계산하는 `Percentile.java`, `Timeline.java` |
| 4 | `scripts` | 자원 지표 기록(`cpu.sh`, `watch.sh`, `waits.sh`), 테스트 실행과 요약(`run-test.sh`, `summary.sh`), GC 로그 요약(`GcSummary.java`), 용량 산정(`capacity.sh`), 최종 테스트(`final-test.sh`) |
| 5 | `bench` | JDBC 설정별 대량 조회와 입력 측정(`JdbcBench.java`), 이자 결산 배치 측정(`InterestBatch.java`) |
| 6 | `load` | nGrinder 없이 부하를 거는 간단한 측정 프로그램(`LoadCheck.java`) |
| 7 | `pinpoint` | Pinpoint 수집 서버와 웹 서버 compose 파일. 앱에 에이전트를 붙일 때는 `compose.pinpoint.yaml` 을 함께 쓴다 |

각 파일의 첫 줄 주석에 그 파일을 쓰는 편과 실행 방법이 적혀 있다.

## 앱 설정 바꾸기

앱의 힙 크기, 커넥션 풀 크기, 톰캣 스레드 수, CPU 수는 셸 변수로 바꿔 다시 띄운다.

| 순번 | 셸 변수 | 기본값 | 예 |
| --- | --- | --- | --- |
| 1 | `JAVA_OPTS` | `-Xms512m -Xmx512m` | `JAVA_OPTS='-Xms1g -Xmx1g' docker compose up -d app` |
| 2 | `POOL_SIZE` | `10` | `POOL_SIZE=20 docker compose up -d app` |
| 3 | `TOMCAT_THREADS` | `50` | `TOMCAT_THREADS=100 docker compose up -d app` |
| 4 | `APP_CPUS` | `2` | `APP_CPUS=1 docker compose up -d app` |

## 정리

```bash
cd ngrinder && docker compose down && cd ..
docker compose down          # 볼륨까지 지우려면 docker compose down -v
```
