# 채널계·정보계 연계 실습

작은 계정계(core-app) 앞에 MCI 역할의 앱(mci-app)과 인터넷뱅킹 채널계 역할의 앱(channel-app)을 두고,
뒤에는 정보계 역할의 스키마(info)와 연계 배치(info-batch)를 두어 데이터를 주고받는 실습 코드입니다.

| 폴더 | 역할 | 포트 |
| --- | --- | --- |
| `core-app` | 계정계. 잔액 조회(BAL01), 거래 내역 조회(HIS01), 이체(TRF01) | 18081 |
| `mci-app` | MCI 역할. 공통 헤더를 검사하고 거래 코드로 보낼 시스템을 정한다 | 18080 |
| `channel-app` | 인터넷뱅킹 채널계 역할. 화면 요청을 거래로 바꿔 MCI로 보낸다 | 18090 |
| `info-batch` | 정보계 연계 배치. 추출, 적재, 변경분 반영, 대조, 운영 점검 | - |
| `integration-test` | 로컬 Oracle 19c 또는 Testcontainers로 띄운 Oracle로 위 앱과 배치를 함께 시험한다 | - |
| `db` | 사용자, 테이블, 실습 데이터를 만드는 SQL | - |

## 준비물

- JDK 25
- Docker
- Oracle Database 19c 이미지 `oracle/database:19.3.0-ee`. Oracle이 배포하지 않으므로 직접 빌드한다.
  빌드 방법은 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install)에 있다.

## DB 준비

```bash
cp oracle_pwd.txt.example oracle_pwd.txt   # 비밀번호를 바꿔 적는다
docker compose up -d
docker logs -f inner-oracle                 # DATABASE IS READY TO USE! 가 나오면 Ctrl+C
```

처음 실행하면 데이터베이스를 만드느라 몇 분 걸립니다. SID는 `ORCLCDB`, PDB는 `ORCLPDB1` 입니다.
두 시리즈의 DB를 함께 띄울 수 있게 `compose.yaml` 에서 SGA를 2048MB, PGA를 512MB로 줄였습니다.

7편의 리두 로그 방식 변경 데이터 캡처는 DB가 ARCHIVELOG 모드여야 합니다. `compose.yaml` 의 `ENABLE_ARCHIVELOG: "true"` 로
DB를 처음 만들 때 ARCHIVELOG 모드로 만듭니다. 이 값은 볼륨이 비어 있을 때만 적용되므로, 먼저 확인합니다.

```bash
echo "select log_mode from v\$database;" | docker exec -i inner-oracle sqlplus -s / as sysdba
```

SQL은 아래 순서로 실행합니다.

```bash
docker exec -i inner-oracle sqlplus -s / as sysdba < db/01_create_users.sql
docker exec -i inner-oracle sqlplus -s core/core123@localhost:1521/ORCLPDB1 < db/02_core.sql
docker exec -i inner-oracle sqlplus -s core/core123@localhost:1521/ORCLPDB1 < db/03_core_data.sql
docker exec -i inner-oracle sqlplus -s info/info123@localhost:1521/ORCLPDB1 < db/04_info.sql
docker exec -i inner-oracle sqlplus -s core/core123@localhost:1521/ORCLPDB1 < db/05_grants.sql
docker exec -i inner-oracle sqlplus -s replica/replica123@localhost:1521/ORCLPDB1 < db/06_replica.sql
```

실습 데이터를 처음 상태로 되돌릴 때는 `db/99_reset.sql` 을 sysdba로 실행합니다.
사용자까지 지우고 처음부터 다시 만들려면 `db/00_drop_users.sql` 을 sysdba로 실행한 뒤 위 SQL을 다시 실행합니다.

## 빌드와 실행

| 할 일 | Gradle | Maven |
| --- | --- | --- |
| 빌드와 전체 테스트 | `./gradlew build` | `./mvnw verify` |
| 테스트 없이 빌드 | `./gradlew assemble` | `./mvnw package -DskipTests` |
| 계정계 실행 | `java -jar core-app/build/libs/core-app-0.1.0.jar` | `java -jar core-app/target/core-app-0.1.0-exec.jar` |
| MCI 실행 | `java -jar mci-app/build/libs/mci-app-0.1.0.jar` | `java -jar mci-app/target/mci-app-0.1.0-exec.jar` |
| 채널계 실행 | `java -jar channel-app/build/libs/channel-app-0.1.0.jar` | `java -jar channel-app/target/channel-app-0.1.0-exec.jar` |
| 정보계 배치 | `java -jar info-batch/build/libs/info-batch-0.1.0.jar <작업>` | `java -jar info-batch/target/info-batch-0.1.0.jar <작업>` |

계정계의 시각을 고정하려면 `--inner.now=2026-12-17T10:00:00` 을 붙입니다.
정보계 배치의 작업 목록은 인자 없이 실행하면 나옵니다.

## 통합 테스트

통합 테스트는 DB를 두 방식 가운데 하나로 준비합니다. 두 방식 모두 테스트 23개가 같은 결과로 통과합니다.

| 방식 | 조건 | DB |
| --- | --- | --- |
| 로컬 19c | 환경 변수 `ORACLE_URL` 이 있을 때 | 위에서 띄운 `inner-oracle`(Oracle 19c) |
| Testcontainers | `ORACLE_URL` 이 없을 때 | `gvenzl/oracle-free:23.26.4-slim-faststart`(Oracle AI Database 26ai Free) |

로컬 19c 방식은 `inner-oracle` 안에서 `db/00_drop_users.sql` 로 실습 사용자를 지운 뒤 `db` 폴더의 SQL로 다시 만들고 테스트합니다.
그래서 실습하던 데이터는 남지 않습니다. 테스트가 끝난 뒤 실습을 이어 하려면 `db/00_drop_users.sql` 과 위 SQL을 다시 실행합니다.

```bash
ORACLE_URL=jdbc:oracle:thin:@localhost:1571/ORCLPDB1 ./gradlew :integration-test:test
ORACLE_URL=jdbc:oracle:thin:@localhost:1571/ORCLPDB1 ./mvnw verify
```

Testcontainers 방식은 26ai Free 컨테이너를 따로 띄워 ARCHIVELOG 모드로 바꾸고, `db` 폴더의 SQL에 적힌 PDB 이름 `ORCLPDB1` 을
26ai Free의 `FREEPDB1` 로 바꿔 실행합니다. 19c 이미지는 직접 빌드해야 하므로, 공개 저장소의 GitHub Actions는 이 방식으로 테스트합니다.
컨테이너 이름이 `inner-oracle` 이 아니면 `ORACLE_CONTAINER` 로, CDB 서비스 이름이 `ORCLCDB` 가 아니면 `ORACLE_CDB` 로 바꿉니다.
