# 채널계·정보계 연계 실습

작은 계정계(core-app) 앞에 MCI 역할의 앱(mci-app)과 인터넷뱅킹 채널계 역할의 앱(channel-app)을 두고,
뒤에는 정보계 역할의 스키마(info)와 연계 배치(info-batch)를 두어 데이터를 주고받는 실습 코드입니다.

| 폴더 | 역할 | 포트 |
| --- | --- | --- |
| `core-app` | 계정계. 잔액 조회(BAL01), 거래 내역 조회(HIS01), 이체(TRF01) | 18081 |
| `mci-app` | MCI 역할. 공통 헤더를 검사하고 거래 코드로 보낼 시스템을 정한다 | 18080 |
| `channel-app` | 인터넷뱅킹 채널계 역할. 화면 요청을 거래로 바꿔 MCI로 보낸다 | 18090 |
| `info-batch` | 정보계 연계 배치. 추출, 적재, 변경분 반영, 대조, 운영 점검 | - |
| `integration-test` | Testcontainers로 Oracle을 띄워 위 앱과 배치를 함께 시험한다 | - |
| `db` | 사용자, 테이블, 실습 데이터를 만드는 SQL | - |

## 준비물

- JDK 25
- Docker(Oracle Database Free 컨테이너, 통합 테스트)

## DB 준비

```bash
cp oracle_pwd.txt.example oracle_pwd.txt   # 비밀번호를 바꿔 적는다
docker compose up -d
docker logs -f inner-oracle                 # DATABASE IS READY TO USE! 가 나오면 Ctrl+C
```

7편의 리두 로그 방식 변경 데이터 캡처는 DB가 ARCHIVELOG 모드여야 합니다. 공식 이미지는 처음부터 ARCHIVELOG 모드입니다.
다른 이미지를 쓰면 먼저 확인합니다.

```bash
echo "select log_mode from v\$database;" | docker exec -i inner-oracle sqlplus -s / as sysdba
```

SQL은 아래 순서로 실행합니다.

```bash
docker exec -i inner-oracle sqlplus -s / as sysdba < db/01_create_users.sql
docker exec -i inner-oracle sqlplus -s core/core123@localhost:1521/FREEPDB1 < db/02_core.sql
docker exec -i inner-oracle sqlplus -s core/core123@localhost:1521/FREEPDB1 < db/03_core_data.sql
docker exec -i inner-oracle sqlplus -s info/info123@localhost:1521/FREEPDB1 < db/04_info.sql
docker exec -i inner-oracle sqlplus -s core/core123@localhost:1521/FREEPDB1 < db/05_grants.sql
docker exec -i inner-oracle sqlplus -s replica/replica123@localhost:1521/FREEPDB1 < db/06_replica.sql
```

실습 데이터를 처음 상태로 되돌릴 때는 `db/99_reset.sql` 을 sysdba로 실행합니다.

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

통합 테스트는 Testcontainers가 `gvenzl/oracle-free:23.26.4-slim-faststart` 이미지를 받아 ARCHIVELOG 모드로 바꾼 뒤 실행합니다.
