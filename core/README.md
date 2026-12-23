# 코어뱅킹 계정계 아키텍처 실습

은행 프레임워크가 공통으로 처리하는 일(거래 처리 흐름, 트랜잭션 경계, 잠금, 이중 처리 방지, 미완료 거래, 채번, 오류 코드, 거래 로그, 영업일, 배치, 대사)을 Java 25, Spring Boot 4.2, Oracle Database 19c Enterprise Edition(19.19.0.0.0)으로 만들어 보는 프로젝트입니다.

| 순번 | 모듈 | 내용 |
| --- | --- | --- |
| 1 | `core-common` | 거래 디스패처, 거래 헤더, 오류 코드, 거래 로그, 영업일, 일자 전환 |
| 2 | `core-account` | 계좌 개설, 입금, 출금, 이체, 취소, 조회 처리기 |
| 3 | `core-online` | 온라인 거래를 받는 웹 애플리케이션(`POST /tx`) |
| 4 | `core-batch` | 일말 잔액 배치 |
| 5 | `db/` | 테이블을 만드는 SQL, 데이터 되돌리기, 대사 SQL |

## 준비물

- JDK 25
- Docker(Oracle Database 19c 컨테이너가 메모리 약 1.6GB를 씁니다)
- 직접 빌드한 19c 이미지 `oracle/database:19.3.0-ee`(빌드 방법은 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install). 라이선스 조건상 이미지는 배포하지 않습니다)

## DB 준비

관리자 비밀번호 파일을 만든 뒤 컨테이너를 시작합니다. 비밀번호는 원하는 값으로 바꿉니다. `oracle_pwd.txt.example` 은 파일 꼴만 보여 주는 예시입니다.

```bash
(umask 077; printf '%s' 'Change_Me_123' > oracle_pwd.txt)
docker compose up -d
until docker logs core-oracle 2>&1 | grep -q 'DATABASE IS READY TO USE!'; do sleep 5; done
```

처음 실행하면 데이터베이스(CDB `ORCLCDB`, PDB `ORCLPDB1`)를 만드느라 5~7분 걸립니다. `compose.yaml` 은 메모리를 SGA 2048MB, PGA 512MB로 지정하고, 한글이 깨지지 않도록 `NLS_LANG` 을 `AMERICAN_AMERICA.AL32UTF8` 로 지정합니다. 반복문이 끝나면 실습 사용자와 테이블을 만듭니다. 실습 사용자는 `core`, 비밀번호는 `core123` 입니다.

```bash
docker exec -i core-oracle sqlplus -s / as sysdba < db/01_create_user.sql
for f in db/02_account.sql db/03_tx_history.sql db/05_tx_guid.sql db/07_numbering.sql db/09_tx_log.sql db/10_business_day.sql db/11_batch.sql db/12_recon.sql; do
  docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 core-oracle sqlplus -s core/core123@localhost:1521/ORCLPDB1 < "$f"
done
```

실습 데이터는 아래 명령으로 처음 상태로 되돌립니다.

```bash
docker exec -i core-oracle sqlplus -s core/core123@localhost:1521/ORCLPDB1 < db/99_reset.sql
```

## 빌드

Gradle과 Maven 설정이 함께 들어 있습니다. 둘 가운데 하나만 쓰면 됩니다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 빌드 | `./gradlew build` | `./mvnw verify` |
| 2 | 온라인 jar | `core-online/build/libs/core-online-0.1.0.jar` | `core-online/target/core-online-0.1.0.jar` |
| 3 | 배치 jar | `core-batch/build/libs/core-batch-0.1.0.jar` | `core-batch/target/core-batch-0.1.0.jar` |

## 실행

아래 명령은 Gradle로 빌드했을 때의 명령입니다. Maven으로 빌드했으면 jar 경로를 위 표의 Maven 경로로 바꿉니다.

온라인 애플리케이션을 실행하고, 다른 터미널에서 거래를 보냅니다.

```bash
java -jar core-online/build/libs/core-online-0.1.0.jar
```

```bash
curl -s localhost:8080/tx -H 'Content-Type: application/json' \
  -d '{"header":{"txCode":"AC2001","channel":"BRANCH","guid":"20261215-BR-000001"},"body":{"accountNo":"100-01-000001","amount":30000,"memo":"창구 입금"}}'
```

일말 잔액 배치와 대사는 이렇게 실행합니다.

```bash
java -jar core-batch/build/libs/core-batch-0.1.0.jar --biz-date=20261215 --parts=4
(echo "DEFINE prev = 20261214"; echo "DEFINE biz = 20261215"; cat db/12_recon_check.sql) \
  | docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 core-oracle sqlplus -s core/core123@localhost:1521/ORCLPDB1
```

## 설정

온라인 애플리케이션과 배치는 아래 환경 변수와 인자를 읽습니다.

| 순번 | 이름 | 뜻 | 기본값 |
| --- | --- | --- | --- |
| 1 | `ORACLE_PORT` | `docker compose` 가 여는 Mac 쪽 DB 포트 | `1521` |
| 2 | `DB_URL` | 애플리케이션이 접속할 DB 주소 | `jdbc:oracle:thin:@//localhost:1521/ORCLPDB1` |
| 3 | `DB_USER`, `DB_PASSWORD` | DB 사용자와 비밀번호 | `core`, `core123` |
| 4 | `SERVER_PORT` | 온라인 애플리케이션의 포트 | `8080` |
| 5 | `CORE_NOW` | 시스템 시각을 고정한 값(예: `2026-12-15T23:40:00`) | 고정하지 않음 |
| 6 | `CORE_NUMBERING` | 계좌 일련번호 방식(`sequence`, `table`) | `sequence` |
| 7 | `CORE_TXLOG_MODE` | 거래 로그를 남기는 시점(`after`, `inside`) | `after` |
| 8 | `--biz-date` | 배치가 처리할 영업일 | 없음(필수) |
| 9 | `--parts` | 배치를 나눠 병렬로 실행할 범위 수 | `1` |
| 10 | `--chunk` | 배치가 한 번에 커밋할 건수 | `1000` |
| 11 | `--fail-at` | 실습용으로 실패를 일으킬 계좌번호 | 없음 |
