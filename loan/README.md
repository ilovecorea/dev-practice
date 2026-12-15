# 코어뱅킹 여신 연동 실습

작은 여신 시스템을 만들어 수신 시스템, 고객 원장과 연동해 보는 프로젝트입니다. 대출 이자 자동이체, 예금담보대출과 질권, 상계, 고객 번호 병합, 시스템 사이 거래 정합성, 마감 배치 순서를 Java 25, Spring Boot 4.2, Oracle Database Free로 실행합니다.

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `src/` | 상환 스케줄 계산과 대출 실행(JDBC). Maven에서는 `loan-jdbc` 모듈이 빌드합니다 |
| 2 | `deposit-app` | 수신 앱(포트 8081). 계좌, 입출금, 질권, 지급정지, 수신 마감 |
| 3 | `loan-app` | 여신 앱(포트 8082). 자동이체, 예금담보대출, 상계, 아웃박스, 여신 마감 |
| 4 | `customer-app` | 고객 원장 앱(포트 8083). 고객 적재, 고객 번호 병합 |
| 5 | `integration-test` | 세 앱을 한 JVM에서 실행하는 통합 테스트(Testcontainers) |
| 6 | `db/` | 사용자와 테이블을 만드는 SQL, 실습 데이터 적재와 조회 SQL |
| 7 | `closing/run-closing.sh` | 일마감 작업을 의존 관계 순서대로 실행하는 스크립트 |

## 준비물

- JDK 25
- Docker(Oracle Database Free 컨테이너에 메모리 2GB, 저장 공간 13GB 이상)
- Maven과 Gradle은 설치하지 않아도 됩니다. Gradle Wrapper(`gradlew`)와 Maven Wrapper(`mvnw`)가 필요한 버전을 내려받습니다.

## DB 준비

관리자 비밀번호 파일을 만든 뒤 컨테이너를 시작합니다. 비밀번호는 원하는 값으로 바꿉니다. `oracle_pwd.txt.example` 은 파일 꼴만 보여 주는 예시입니다.

```bash
(umask 077; printf '%s' 'Change_Me_123' > oracle_pwd.txt)
docker compose up -d
docker compose logs oracle | grep READY
```

`DATABASE IS READY TO USE!` 가 나오면 실습 사용자 세 개(`loan`, `deposit`, `cust`)와 테이블을 만듭니다. 비밀번호는 각각 `loan123`, `deposit123`, `cust123` 입니다.

```bash
for f in db/01_create_user.sql db/04_create_deposit_user.sql db/17_create_customer_user.sql; do
  docker exec -i loan-oracle sqlplus -s / as sysdba < "$f"
done
for f in db/02_create_loan_tables.sql db/06_create_repayment_table.sql db/10_create_collateral_table.sql db/14_create_setoff_tables.sql db/22_create_customer_change_tables.sql db/29_create_transfer_outbox_tables.sql db/35_create_loan_closing_tables.sql; do
  docker exec -i loan-oracle sqlplus -s loan/loan123@//localhost:1521/FREEPDB1 < "$f"
done
for f in db/05_create_deposit_tables.sql db/09_create_pledge_table.sql db/13_create_hold_table.sql db/22_create_customer_change_tables.sql db/28_create_request_table.sql db/33_widen_ref_no.sql db/34_create_deposit_closing_tables.sql; do
  docker exec -i loan-oracle sqlplus -s deposit/deposit123@//localhost:1521/FREEPDB1 < "$f"
done
docker exec -i loan-oracle sqlplus -s cust/cust123@//localhost:1521/FREEPDB1 < db/18_create_customer_tables.sql
```

나머지 SQL 파일(데이터 적재와 조회)은 각 편의 실습 순서대로 실행합니다.

## 키 파일 만들기

고객 원장 앱은 실명번호를 암호화하는 키와 해시 키를 환경 변수로 받습니다. 처음 한 번만 키 파일을 만들고, 만든 파일은 커밋하지 않습니다. 형식은 `customer-keys.env.example` 에 있습니다.

```bash
(umask 077; printf 'CUST_ENC_KEY=%s\nCUST_HASH_KEY=%s\n' "$(openssl rand -base64 32)" "$(openssl rand -base64 32)" > customer-keys.env)
```

키를 새로 만들면 이미 저장한 실명번호를 복호화할 수 없으므로, 실습은 같은 키로 이어서 실행합니다.

## 앱 실행

앱마다 터미널 창을 따로 열어 실행합니다.

| 순번 | 앱 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 수신 앱 | `./gradlew -q :deposit-app:bootJar && java -jar deposit-app/build/libs/deposit-app.jar` | `./mvnw -q -pl deposit-app -am package -DskipTests && java -jar deposit-app/target/deposit-app-0.1.0-exec.jar` |
| 2 | 여신 앱 | `./gradlew -q :loan-app:bootJar && java -jar loan-app/build/libs/loan-app.jar` | `./mvnw -q -pl loan-app -am package -DskipTests && java -jar loan-app/target/loan-app-0.1.0-exec.jar` |
| 3 | 고객 원장 앱 | `set -a; source customer-keys.env; set +a; ./gradlew -q :customer-app:bootJar && java -jar customer-app/build/libs/customer-app.jar` | `set -a; source customer-keys.env; set +a; ./mvnw -q -pl customer-app -am package -DskipTests && java -jar customer-app/target/customer-app-0.1.0-exec.jar` |

대출을 실행하는 JDBC 프로그램(`./gradlew -q openLoans`, `./gradlew -q openClosingLoans`)은 Gradle로만 실행합니다.

## 테스트

통합 테스트는 Testcontainers로 Oracle Database Free 컨테이너(`gvenzl/oracle-free:23.26.4-slim-faststart`)를 새로 띄우고, 세 앱을 빈 포트로 실행합니다. 실습용 컨테이너 `loan-oracle` 과 데이터는 쓰지 않으므로, `loan-oracle` 이 실행 중이어도 됩니다.

| 순번 | 할 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 전체 빌드와 통합 테스트 | `./gradlew build` | `./mvnw verify` |
| 2 | 통합 테스트만 실행 | `./gradlew :integration-test:test` | `./mvnw verify -pl integration-test -am` |
| 3 | 테스트 결과 보고서 | `integration-test/build/reports/tests/test/index.html` | `integration-test/target/failsafe-reports/` |

Docker 소켓이 `/var/run/docker.sock` 에 없는 환경(예: OrbStack)에서는 `DOCKER_HOST` 로 소켓 위치를 알려 줍니다.

```bash
export DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock
```
