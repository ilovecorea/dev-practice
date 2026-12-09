# 금융 시스템 테스트 실습

작은 수신 업무(정기예금, 입출금 예금) 코드를 단위, 통합, 업무 시나리오의 세 단계로 테스트하는 예제다. 통합 테스트와 업무 시나리오 테스트는 Testcontainers로 Oracle Database Free 컨테이너를 띄워 실행한다.

## 준비물

- JDK 25. Gradle은 포함된 Wrapper(`./gradlew`)가 내려받는다.
- Docker. 통합 테스트와 업무 시나리오 테스트가 `gvenzl/oracle-free:23.26.4-slim-faststart` 이미지를 받는다.

Docker 소켓이 `/var/run/docker.sock` 에 없는 환경(예: OrbStack)에서는 `DOCKER_HOST` 로 소켓 위치를 알려 준다.

```bash
export DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock
```

## 실행

단위 테스트는 Docker 없이 실행된다.

```bash
./gradlew test
```

통합 테스트와 업무 시나리오 테스트는 Oracle 컨테이너를 띄운다.

```bash
./gradlew integrationTest
./gradlew scenarioTest
```

세 단계를 모두 실행하고 커버리지 보고서를 만든 뒤, 커버리지 기준을 넘는지 확인한다.

```bash
./gradlew clean test integrationTest scenarioTest coverageReport coverageCheck
```

결함 지표와 완료 판정 보고서는 테스트를 실행한 뒤에 출력한다. 마지막 인자는 기준일이다.

```bash
java tools/DefectReport.java docs/defects.csv 2026-12-09
java tools/AcceptanceReport.java docs/requirements.csv build/test-results docs/defects.csv build/reports/jacoco/coverageReport/coverageReport.csv 2026-12-09
```

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `src/main` | 정기예금, 이자 계산, 영업일 계산, 입출금 처리 |
| 2 | `src/test` | 단위 테스트(`*Test`), 통합 테스트(`*IT`, `integration` 태그), 업무 시나리오 테스트(`scenario` 태그) |
| 3 | `src/test/resources` | 테이블 생성 SQL, 가명 처리 SQL, 업무 시나리오 파일(CSV) |
| 4 | `docs` | 요구사항 추적표, 결함 관리대장 |
| 5 | `tools` | 결함 지표와 완료 판정 보고서를 출력하는 Java 프로그램 |
| 6 | `ci`, `Jenkinsfile` | 폐쇄망용 Jenkins 이미지와 파이프라인. 사내 레지스트리 주소(`localhost:5050`)는 실습용 값이다 |

Jenkins 실습에서는 관리자 비밀번호를 파일로 만들어 환경 변수 `JENKINS_ADMIN_PASSWORD` 로 넘긴다. 비밀번호 파일은 저장소에 넣지 않는다.
