# deposit: 코어뱅킹 수신 업무 실습

작은 수신 계정계(계좌 개설, 입출금과 취소, 이자 계산과 결산, 정기예금과 정기적금, 이자 과세, 계좌 제한, 일마감)를 Java 25와 Oracle Database 19c Enterprise Edition(19.19.0.0.0)으로 만드는 실습 코드입니다.

## 준비물

- Docker(Oracle Database 19c 컨테이너 실행)
- 직접 빌드한 19c 이미지 `oracle/database:19.3.0-ee`(빌드 방법은 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install). 라이선스 조건상 이미지는 배포하지 않습니다)
- JDK 25
- `openssl`(암호화 키 생성)

## 준비

```bash
# 1. Oracle 관리자 비밀번호 파일(원하는 값으로 바꿉니다)
(umask 077; printf '%s' 'Secret_456' > oracle_pwd.txt)

# 2. 데이터베이스 시작(처음 실행하면 데이터베이스를 만드느라 약 7분 걸립니다)
docker compose up -d
until docker logs deposit-oracle 2>&1 | grep -q 'DATABASE IS READY TO USE!'; do sleep 5; done

# 3. 실습 사용자 만들기와 편별 테이블 만들기(db/ 폴더의 파일 번호 순서대로)
docker exec -i deposit-oracle sqlplus -s / as sysdba < db/01_create_user.sql
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 deposit-oracle sqlplus -s deposit/deposit123@//localhost:1521/ORCLPDB1 < db/02_create_account_tables.sql

# 4. 주민등록번호 암호화 키 파일(처음 한 번)과 환경 변수
(umask 077; printf 'RN_ENC_KEY=%s\nRN_MAC_KEY=%s\n' "$(openssl rand -base64 32)" "$(openssl rand -base64 32)" > keys.env)
set -a; source ./keys.env; set +a
```

접속 정보는 환경 변수 `DB_URL`, `DB_USER`, `DB_PASSWORD` 로 바꿀 수 있습니다. 기본값은 `jdbc:oracle:thin:@//localhost:1521/ORCLPDB1`, `deposit`, `deposit123` 입니다.

## 빌드

| 도구 | 명령 |
| --- | --- |
| Gradle | `./gradlew build` |
| Maven | `./mvnw verify` |

## 편별 데모 실행

각 편의 데모는 그 편의 `db/NN_create_*.sql` 을 실행한 뒤에 실행합니다.

이 폴더의 거래와 해지 코드에는 10편의 계좌 제한 검사와 11편의 마감 검사가 들어 있습니다. 두 검사가 읽는 테이블이 없으면 3편부터 9편까지의 입출금과 해지 데모에서 ORA-00942가 발생합니다. 3편의 `db/03_create_transaction_tables.sql` 을 실행한 뒤에 아래 두 파일도 실행합니다. 10편과 11편에서는 이 두 파일을 다시 실행하지 않습니다.

```bash
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 deposit-oracle sqlplus -s deposit/deposit123@//localhost:1521/ORCLPDB1 < db/10_create_restriction.sql
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 deposit-oracle sqlplus -s deposit/deposit123@//localhost:1521/ORCLPDB1 < db/11_create_closing.sql
```

| 편 | Gradle | Maven |
| --- | --- | --- |
| 1편 | `./gradlew -q run` | `./mvnw -q compile exec:java` |
| 2편 | `./gradlew -q openDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.account.AccountOpenDemo` |
| 3편 | `./gradlew -q txnDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.txn.TxnDemo` |
| 3편 | `./gradlew -q raceDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.txn.RaceDemo` |
| 4편 | `./gradlew -q cancelDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.txn.CancelDemo` |
| 5편 | `./gradlew -q doubleDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.interest.DoubleDemo` |
| 5편 | `./gradlew -q interestDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.interest.InterestDemo` |
| 5편 | `./gradlew -q mistakeDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.interest.MistakeDemo` |
| 6편 | `./gradlew -q settleDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.settle.SettleDemo` |
| 7편 | `./gradlew -q timeDepositDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.time.TimeDepositDemo` |
| 8편 | `./gradlew -q installmentDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.installment.InstallmentDemo` |
| 9편 | `./gradlew -q taxDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.tax.TaxDemo` |
| 10편 | `./gradlew -q restrictionDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.restrict.RestrictionDemo` |
| 11편 | `./gradlew -q closingDemo` | `./mvnw -q compile exec:java -Dexec.mainClass=com.example.deposit.closing.ClosingDemo` |
