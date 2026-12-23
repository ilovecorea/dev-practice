# 레거시 소스 전환 실습

Java 8, Spring 4.3, iBATIS 2.3으로 만든 작은 수신 업무 레거시 프로젝트를 Java 25, Spring Boot 4.2, MyBatis 3.5로 단계별로 옮기는 실습 파일입니다. 폴더마다 전환 단계 하나의 결과가 들어 있습니다.

## 준비물

- JDK 8(레거시 프로젝트 실행용)과 JDK 25
- Docker(Docker Compose 포함). 실습 DB로 Oracle Database 19c Enterprise Edition(19.19.0.0.0)을 띄웁니다.
- 19c 이미지 `oracle/database:19.3.0-ee`. 이 이미지는 공개 레지스트리에 없으므로, [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install)의 방법으로 설치 파일을 받아 직접 빌드합니다. 설치 파일의 라이선스(Oracle Technology Network License Agreement)는 개발, 시험, 시제품 제작, 시연 용도의 사용만 허용하고 제3자 배포를 금지하므로, 빌드한 이미지는 실습하는 컴퓨터에서만 씁니다.
- Maven과 Gradle은 설치하지 않아도 됩니다. Maven Wrapper(`mvnw`)는 Maven 3.10.2를, Gradle Wrapper(`gradlew`)는 Gradle 9.9.3을 내려받습니다.

명령의 `$(/usr/libexec/java_home -v 25)` 는 macOS에서 JDK 경로를 찾는 명령입니다. 다른 운영체제에서는 JDK 설치 경로로 바꿉니다.

비밀번호 파일은 저장소에 넣지 않습니다. `oracle_pwd.txt` 는 실습용 Oracle 관리자 비밀번호 파일이고, `oracle_pwd.txt.example` 을 복사해 만듭니다.

```bash
(umask 077; cp oracle_pwd.txt.example oracle_pwd.txt)
```

## 실습 DB

처음 시작하면 시작 스크립트가 CDB `ORCLCDB` 와 PDB `ORCLPDB1` 을 만드느라 실습 환경에서 약 8분이 걸렸습니다. DB가 준비되면 로그에 `DATABASE IS READY TO USE!` 가 나옵니다. 이 줄이 나온 뒤 사용자, 테이블, 데이터를 만듭니다. `compose.yaml` 은 다른 실습 DB와 함께 실행해도 메모리가 부족하지 않도록 SGA를 2048MB, PGA를 512MB로 지정하고, 컨테이너 안의 SQL*Plus가 한글을 UTF-8로 주고받도록 `NLS_LANG` 을 지정합니다.

1521 포트를 다른 프로그램이 쓰고 있으면 `ORACLE_PORT=1601 docker compose up -d` 처럼 Mac 쪽 포트를 바꿔 시작합니다. 이때 애플리케이션은 `-Ddb.url=jdbc:oracle:thin:@//localhost:1601/ORCLPDB1` 로 접속 주소를 넘겨 실행합니다. `docker exec` 명령은 컨테이너 안의 1521 포트로 접속하므로 바꾸지 않습니다.

```bash
docker compose up -d
docker compose logs oracle | grep READY
docker exec -i legacy-oracle sqlplus -s / as sysdba < db/01_create_user.sql
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 legacy-oracle sqlplus -s legacy/legacy123@//localhost:1521/ORCLPDB1 < db/02_schema.sql
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 legacy-oracle sqlplus -s legacy/legacy123@//localhost:1521/ORCLPDB1 < db/03_data.sql
```

## 단계별 폴더

애플리케이션은 모두 `http://localhost:8080/tx.do` 로 거래를 받습니다. 한 번에 하나만 실행합니다.

| 폴더 | 단계 | 실행 |
| --- | --- | --- |
| `.`(루트) | 레거시 프로젝트(Java 8, Spring 4.3, iBATIS 2.3) | `JAVA_HOME=$(/usr/libexec/java_home -v 1.8) ./mvnw -B jetty:run` |
| `java25` | Java 25로 컴파일하고 실행 | `cd java25 && JAVA_HOME=$(/usr/libexec/java_home -v 25) ../mvnw -B jetty:run` |
| `boot` | Spring Boot 4.2로 전환 | `cd boot && JAVA_HOME=$(/usr/libexec/java_home -v 25) ../mvnw -B -q clean package && java -jar target/legacy-deposit.jar` |
| `framework` | 공통 모듈을 새 프레임워크 기능으로 이식 | `boot` 와 같음(`framework` 폴더에서) |
| `mybatis` | iBATIS SQL 맵을 MyBatis 매퍼로 이식 | `boot` 와 같음(`mybatis` 폴더에서) |

Gradle로도 같은 결과물을 만들 수 있습니다. 실습 폴더에서 한 번 실행하면 다섯 프로젝트를 모두 빌드하고, Gradle이 설치된 JDK 8과 JDK 25를 찾아 프로젝트마다 맞는 JDK로 컴파일합니다. 글은 Maven 명령으로 설명하고, Jetty 실행(`jetty:run`)은 Maven으로만 합니다.

| 할 일 | Maven | Gradle |
| --- | --- | --- |
| 레거시 프로젝트 빌드 | `JAVA_HOME=$(/usr/libexec/java_home -v 1.8) ./mvnw -B package` | `./gradlew build` 로 다섯 프로젝트를 함께 빌드 |
| 단계 폴더 빌드 | `JAVA_HOME=$(/usr/libexec/java_home -v 25) ./mvnw -B -f boot/pom.xml package` | `./gradlew :boot:build` |
| 결과물 위치 | `target/legacy-deposit.war`, `boot/target/legacy-deposit.jar` | `build/libs/legacy-deposit.war`, `boot/build/libs/legacy-deposit.jar` |

두 도구가 만든 WAR, JAR 파일에는 같은 클래스와 같은 버전의 라이브러리가 들어 있습니다. Spring Boot가 관리하는 `ojdbc8` 버전은 Maven 설정과 같은 19.33.0.0으로 고정했습니다.

거래 하나를 보내 확인합니다.

```bash
curl -s -X POST http://localhost:8080/tx.do -d txCode=DP1001 -d acctNo=11012345678901
```

## 도구

`tools` 폴더의 Java 파일은 JDK 25의 `java` 로 바로 실행합니다(예: `java tools/Regression.java`). 명령은 실습 폴더에서 실행합니다.

| 파일 | 내용 |
| --- | --- |
| `tools/extract-rules.sh` | 업무 규칙 후보와 오류 코드 찾기 |
| `tools/trace-tx.sh` | 거래 코드에서 호출 흐름 따라가기 |
| `tools/http-check.sh`, `tools/http-check-fw.sh` | 전환 전후 응답 비교용 요청 보내기 |
| `tools/TxServiceConvert.java` | 거래 코드 매핑을 `@TxCode` 어노테이션으로 바꾸기 |
| `tools/SqlMapConvert.java` | iBATIS SQL 맵을 MyBatis 매퍼로 바꾸기 |
| `tools/ConcurrentCall.java`, `tools/ConcurrentDeposit.java` | 동시 요청 보내기 |
| `tools/Regression.java` | 회귀 검증 입력 보내기(`run`)와 결과 대조(`compare`) |
| `tools/reset-data.sh` | DB 데이터를 처음 상태로 되돌리기 |
| `tools/progress.sh` | 작업 진척률과 검증 진척률 계산하기 |

`tools/DateCompare.java` 와 `tools/TxKeyCheck.java` 는 실습 프로젝트의 클래스를 쓰므로, 빌드한 폴더의 클래스를 클래스 경로에 넣어 실행합니다.

```bash
java -cp java25/target/classes tools/DateCompare.java
```

## 정리

```bash
docker compose down -v
```
