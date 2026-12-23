# 금융 시스템 테스트 실습

작은 수신 업무(정기예금, 입출금 예금) 코드를 단위, 통합, 업무 시나리오의 세 단계로 테스트하는 예제다. 통합 테스트와 업무 시나리오 테스트는 Oracle DB에서 실행한다. 환경 변수 `ORACLE_URL` 을 지정하면 로컬 Oracle Database 19c 컨테이너에 접속하고, 지정하지 않으면 Testcontainers로 Oracle AI Database 26ai Free 컨테이너를 띄운다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받는다.
- Docker. Testcontainers 방식은 `gvenzl/oracle-free:23.26.4-slim-faststart` 이미지를 받는다.
- 로컬 19c 방식에는 Oracle Database 19c 이미지 `oracle/database:19.3.0-ee` 가 필요하다. Oracle은 이 이미지를 배포하지 않으므로 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install)의 방법으로 직접 빌드한다. 빌드한 이미지는 라이선스 조건상 다른 사람에게 배포할 수 없다.

Docker 소켓이 `/var/run/docker.sock` 에 없는 환경(예: OrbStack)에서는 `DOCKER_HOST` 로 소켓 위치를 알려 준다.

```bash
export DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock
```

## DB 준비(로컬 19c 방식)

관리자 비밀번호 파일을 만든 뒤 컨테이너를 시작한다. 비밀번호는 원하는 값으로 바꾼다. `oracle_pwd.txt.example` 은 파일 꼴만 보여 주는 예시다.

```bash
(umask 077; printf '%s' 'Change_Me_123' > oracle_pwd.txt)
docker compose up -d
docker logs test-oracle 2>&1 | grep 'DATABASE IS READY TO USE!'
```

처음 시작하면 데이터베이스를 만드느라 6분 안팎이 걸린다. 위 `grep` 이 한 줄을 출력하면 준비된 것이다. 컨테이너 이름은 `test-oracle`, 포트는 1541, SID는 `ORCLCDB`, PDB는 `ORCLPDB1` 이다. 노트북에서 다른 실습 DB와 함께 실행할 수 있게 SGA를 2048MB, PGA를 512MB로 줄였다.

준비되면 통합 테스트 전용 사용자 `test` 를 한 번 만든다. 비밀번호는 Testcontainers의 기본 계정과 같은 `test` 다.

```bash
docker exec -i test-oracle sqlplus -s / as sysdba < db/01_create_test_user.sql
```

## 테스트 DB 방식

통합 테스트와 업무 시나리오 테스트는 환경 변수 `ORACLE_URL` 에 따라 두 방식 가운데 하나로 DB에 접속한다.

| 순번 | 방식 | 조건 | DB |
| --- | --- | --- | --- |
| 1 | 로컬 19c | `ORACLE_URL` 지정 | 이미 떠 있는 `test-oracle`(Oracle Database 19c EE 19.19). 계정은 `ORACLE_USER`, `ORACLE_PASSWORD` 로 바꿀 수 있고 기본값은 `test`/`test` 다 |
| 2 | Testcontainers | `ORACLE_URL` 미지정 | 테스트가 띄우는 `gvenzl/oracle-free:23.26.4-slim-faststart`(Oracle AI Database 26ai Free). 공개 저장소의 GitHub Actions도 이 방식으로 실행한다 |

로컬 19c 방식은 테스트를 시작할 때 접속한 사용자의 테이블, 시퀀스, 프로시저를 모두 지운다. 그래서 테스트 전용 사용자로만 접속한다. 아래 표의 명령 앞에 환경 변수를 붙이면 로컬 19c 방식으로 실행된다.

```bash
ORACLE_URL=jdbc:oracle:thin:@//localhost:1541/ORCLPDB1 ./gradlew integrationTest
ORACLE_URL=jdbc:oracle:thin:@//localhost:1541/ORCLPDB1 ./mvnw verify -Dit.groups=integration -Djacoco.skip=true
```

## 실행

Gradle(`build.gradle`)과 Maven(`pom.xml`) 설정이 함께 들어 있고, 어느 쪽으로 실행해도 같은 테스트 50건이 실행된다. 둘 가운데 하나를 골라 쓴다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 단위 테스트(Docker 없이 실행) | `./gradlew test` | `./mvnw test` |
| 2 | 통합 테스트 | `./gradlew integrationTest` | `./mvnw verify -Dit.groups=integration -Djacoco.skip=true` |
| 3 | 업무 시나리오 테스트 | `./gradlew scenarioTest` | `./mvnw verify -Dit.groups=scenario -Djacoco.skip=true` |
| 4 | 세 단계 모두와 커버리지 기준 확인 | `./gradlew clean test integrationTest scenarioTest coverageReport coverageCheck` | `./mvnw clean verify` |

Maven의 2번과 3번은 단위 테스트를 먼저 실행한 뒤 그 태그의 테스트를 실행한다. 한 단계만 실행하면 커버리지가 기준보다 낮게 나오므로 `-Djacoco.skip=true` 로 커버리지 확인을 건너뛴다.

결과가 생기는 위치는 도구마다 다르다.

| 순번 | 결과 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 테스트 결과(JUnit XML) | `build/test-results/` | `target/surefire-reports/`, `target/failsafe-reports/` |
| 2 | 커버리지 보고서(CSV) | `build/reports/jacoco/coverageReport/coverageReport.csv` | `target/site/jacoco-merged/jacoco.csv` |

결함 지표와 완료 판정 보고서는 테스트를 실행한 뒤에 출력한다. 마지막 인자는 기준일이다. `docs/defects.csv` 는 1차 판정 시점의 결함 관리대장이라 판정이 미충족으로 나오고(종료 코드 1), `docs/defects-r2.csv` 를 넘기면 충족으로 나온다.

```bash
java tools/DefectReport.java docs/defects.csv 2026-12-09
```

Gradle로 실행했으면 아래 명령을 쓴다.

```bash
java tools/AcceptanceReport.java docs/requirements.csv build/test-results docs/defects.csv build/reports/jacoco/coverageReport/coverageReport.csv 2026-12-09
```

Maven으로 실행했으면 아래 명령을 쓴다.

```bash
java tools/AcceptanceReport.java docs/requirements.csv target docs/defects.csv target/site/jacoco-merged/jacoco.csv 2026-12-09
```

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `src/main` | 정기예금, 이자 계산, 영업일 계산, 입출금 처리 |
| 2 | `src/test` | 단위 테스트(`*Test`), 통합 테스트(`*IT`, `integration` 태그), 업무 시나리오 테스트(`scenario` 태그) |
| 3 | `src/test/resources` | 테이블 생성 SQL, 가명 처리 SQL, 업무 시나리오 파일(CSV) |
| 4 | `docs` | 요구사항 추적표, 결함 관리대장 |
| 5 | `tools` | 결함 지표와 완료 판정 보고서를 출력하는 Java 프로그램 |
| 6 | `db`, `compose.yaml` | 로컬 19c 컨테이너 설정과 통합 테스트 전용 사용자를 만드는 SQL |
| 7 | `ci`, `Jenkinsfile` | 폐쇄망용 Jenkins 이미지와 파이프라인(Gradle 기준). 사내 레지스트리 주소(`localhost:5050`)는 실습용 값이다 |

Jenkins 실습에서는 관리자 비밀번호를 파일로 만들어 환경 변수 `JENKINS_ADMIN_PASSWORD` 로 넘긴다. 비밀번호 파일은 저장소에 넣지 않는다.
