# 금융 업무 규정 실습

실명확인, 고객확인, 고액현금거래 보고, 의심거래 탐지, 계좌 제한, 상속, 예금 보호, 휴면예금 같은 규정을 Oracle 테이블과 Java 25 코드로 구현해 보는 프로젝트입니다.

| 순번 | 편 | 주제 | SQL(`db/`) | 실행 작업 |
| --- | --- | --- | --- | --- |
| 1 | 1편 | 규정 근거 테이블 | `01`~`03` | `run` |
| 2 | 2편 | 실명확인 | `04`~`07` | `realName` |
| 3 | 3편 | 고객확인 | `08`~`11` | `cdd` |
| 4 | 4편 | 고액현금거래 보고 | `12`~`16` | `ctr` |
| 5 | 5편 | 의심거래 탐지 | `17`~`22` | `str` |
| 6 | 6편 | 계좌 제한 | `23`~`27` | `restriction` |
| 7 | 7편 | 상속 | `28`~`31` | `inheritance` |
| 8 | 8편 | 예금 보호와 휴면예금 | `32`~`35` | `dormant` |
| 9 | 9편 | 감독과 보고 | `36`~`39` | `reserve` |

## 준비물

- JDK 25
- Docker
- Oracle Database 19c Enterprise Edition 이미지 `oracle/database:19.3.0-ee`. 설치 파일을 받아 직접 빌드한 이미지를 씁니다. 빌드 방법은 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install)에 있습니다. 설치 파일의 라이선스(Oracle Technology Network License Agreement)에 따라 이 이미지는 개발, 시험, 시제품 제작, 시연에만 쓰고 다른 사람에게 배포하지 않습니다.

## DB 준비

관리자 비밀번호 파일을 만든 뒤 컨테이너를 시작합니다. 비밀번호 파일은 저장소에 넣지 않습니다. `<관리자 비밀번호>` 자리에 쓸 비밀번호를 적습니다.

```bash
(umask 077; printf '%s' '<관리자 비밀번호>' > oracle_pwd.txt)
```

```bash
docker compose up -d
```

처음 시작하면 빈 볼륨에 데이터베이스(CDB `ORCLCDB`, PDB `ORCLPDB1`)를 만드느라 약 7분 걸립니다. 다른 실습 DB와 함께 실행할 수 있게 `compose.yaml` 에서 SGA를 2048MB, PGA를 512MB로 지정했습니다. 로그에 `DATABASE IS READY TO USE!` 가 나오면 준비가 끝난 것입니다.

```bash
docker compose logs oracle | grep READY
```

실습 사용자 `rulebook` 을 만듭니다. 처음 한 번만 실행합니다.

```bash
docker exec -i rule-oracle sqlplus -s / as sysdba < db/01_create_user.sql
```

나머지 SQL 파일은 번호 순서대로 `rulebook` 계정으로 실행합니다. 이름에 `query` 가 들어간 파일은 결과를 조회하는 SQL이므로 건너뛰어도 됩니다. 이름에 `reset` 이나 `drop` 이 들어간 파일은 그 편의 테이블, 데이터, 계정을 지웁니다. 그래서 그 편을 처음부터 다시 실습할 때만 실행합니다.

`compose.yaml` 의 `NLS_LANG` 은 컨테이너 안의 SQL*Plus가 SQL 파일의 한글을 UTF-8로 보내게 합니다. 빼면 한글이 깨진 채로 저장됩니다.

`19`, `22`, `23` 번은 `01` 번처럼 `/ as sysdba` 로 실행합니다. 파일마다 맨 위 주석에 쓰는 편과 실행 계정이 적혀 있습니다.

```bash
docker exec -i rule-oracle sqlplus -s rulebook/rulebook123@localhost:1521/ORCLPDB1 < db/02_reg_tables.sql
```

`rulebook123` 은 `db/01_create_user.sql` 에서 정한 실습용 비밀번호입니다.

## 실행

Gradle과 Maven 설정이 함께 들어 있습니다. 둘 가운데 하나만 쓰면 됩니다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 빌드 | `./gradlew build` | `./mvnw verify` |
| 2 | 기준 금액 조회(1편) | `./gradlew -q run` | `./mvnw -q compile exec:java` |
| 3 | 실명확인(2편) | `./gradlew -q realName` | `./mvnw -q compile exec:java -Dmain=com.example.rule.RealNameDemo` |
| 4 | 고객확인(3편) | `./gradlew -q cdd` | `./mvnw -q compile exec:java -Dmain=com.example.rule.CddDemo` |
| 5 | 고액현금거래 보고(4편) | `./gradlew -q ctr -PtxDate=2026-12-04` | `./mvnw -q compile exec:java -Dmain=com.example.rule.CtrBatch -Dexec.args=2026-12-04` |
| 6 | 의심거래 탐지(5편) | `./gradlew -q str` | `./mvnw -q compile exec:java -Dmain=com.example.rule.StrDemo` |
| 7 | 계좌 제한(6편) | `./gradlew -q restriction` | `./mvnw -q compile exec:java -Dmain=com.example.rule.RestrictionDemo` |
| 8 | 상속(7편) | `./gradlew -q inheritance` | `./mvnw -q compile exec:java -Dmain=com.example.rule.InheritanceDemo` |
| 9 | 휴면예금(8편) | `./gradlew -q dormant` | `./mvnw -q compile exec:java -Dmain=com.example.rule.DormantDemo` |
| 10 | 지급준비자산(9편) | `./gradlew -q reserve` | `./mvnw -q compile exec:java -Dmain=com.example.rule.ReserveDemo` |

5번에서 날짜를 빼면 2026년 12월 8일 거래를 처리합니다.

## 환경 변수

| 순번 | 이름 | 뜻 | 기본값 |
| --- | --- | --- | --- |
| 1 | `DB_URL` | JDBC 주소 | `jdbc:oracle:thin:@//localhost:1521/ORCLPDB1` |
| 2 | `DB_USER` | DB 사용자 | `rulebook` |
| 3 | `DB_PASSWORD` | DB 비밀번호 | `rulebook123` |
| 4 | `RN_ENC_KEY` | 실명번호를 암호화하는 키(2편, 3편) | 없음 |
| 5 | `RN_HASH_KEY` | 실명번호의 검색용 해시를 만드는 키(2편, 3편) | 없음 |

`realName` 과 `cdd` 작업은 두 키가 있어야 실행됩니다. 실습용 키는 아래처럼 만들고, 같은 터미널에서 두 작업을 실행합니다.

```bash
export RN_ENC_KEY=$(openssl rand -base64 32)
```

```bash
export RN_HASH_KEY=$(openssl rand -base64 32)
```

1521 포트를 다른 프로그램이 쓰고 있으면 `compose.yaml` 의 `"1521:1521"` 에서 앞의 숫자만 바꾸고, `DB_URL` 의 포트를 그 숫자로 맞춥니다.

## 정리

```bash
docker compose down
```

데이터까지 지우려면 `-v` 를 붙입니다.

```bash
docker compose down -v
```
