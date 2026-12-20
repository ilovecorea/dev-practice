# dev-practice

[velog 블로그(@ilovecorea)](https://velog.io/@ilovecorea)의 실습 시리즈에서 만든 코드를 모아 둔 저장소다. 시리즈마다 폴더가 하나이고, 폴더 하나만 받아도 빌드하고 실행할 수 있다.

## 폴더

| 순번 | 폴더 | 시리즈 | 필요한 것 |
| --- | --- | --- | --- |
| 1 | [`test/`](test/) | 금융 시스템 테스트 실습 | JDK 25, Docker |
| 2 | [`java/`](java/) | Java 실습 초급 | JDK 25(버전 비교 예제는 JDK 8, 11, 17, 21도 사용) |
| 3 | [`java-mid/`](java-mid/) | Java 실습 중급 | JDK 25(버전 비교 예제는 JDK 8, 11, 17, 21도 사용) |
| 4 | [`link/`](link/) | 코어뱅킹 대외 연계 실습 | JDK 25 |
| 5 | [`rule/`](rule/) | 금융 업무 규정 실습 | JDK 25, Docker |
| 6 | [`docker/`](docker/) | Docker 실습 | Docker, Docker Compose |
| 7 | [`sec/`](sec/) | 금융 서비스 보안 실습 | JDK 25 |
| 8 | [`trouble/`](trouble/) | Java 서비스 트러블슈팅 실습 | JDK 25, Docker |
| 9 | [`crypto/`](crypto/) | 암호화와 인증서 실습 | OpenSSL 4.1 이상, JDK 25, Python 3 |
| 10 | [`oracle/`](oracle/) | Oracle SQL 실습 | Docker, SQLcl |
| 11 | [`oracle-adv/`](oracle-adv/) | Oracle 실습 심화 | Docker, JDK 25 |
| 12 | [`java8/`](java8/) | Java 8 실습 | JDK 8(비교 예제는 JDK 25도 사용). 빌드 도구 없이 `javac` 로 컴파일한다 |
| 13 | [`perf/`](perf/) | 성능 테스트와 튜닝 실습 | JDK 25, Docker(메모리 6GB 이상) |
| 14 | [`egov/`](egov/) | 전자정부 표준프레임워크 실습 | JDK 17 이상. 표준프레임워크 예제를 따라 Maven 설정만 둔다 |
| 15 | [`egov-adv/`](egov-adv/) | 전자정부 표준프레임워크 실습 심화 | JDK 17 이상(4.3.2 예제는 JDK 8도 사용), Docker, kind. Maven 설정만 둔다 |
| 16 | [`spring/`](spring/) | Spring Boot 실습 초급 | JDK 25, Docker(8~10편, 12편) |
| 17 | [`spring-mid/`](spring-mid/) | Spring Boot 실습 중급 | JDK 25, Docker |
| 18 | [`spring-adv/`](spring-adv/) | Spring Boot 실습 고급 | JDK 25, Docker(11편 변환 전 프로젝트는 JDK 17) |
| 19 | [`eclipse/`](eclipse/) | 이클립스 실습 | Eclipse IDE 2026-12, JDK 8. 이클립스 프로젝트는 빌드 도구 없이 가져오고, `maven8/` 은 Maven, `gradle8/` 은 Gradle Wrapper로 빌드한다 |
| 20 | [`build/`](build/) | 빌드 도구 실습 | JDK 25. 편마다 Maven과 Gradle 프로젝트를 함께 두고, 각 프로젝트의 Wrapper로 빌드한다 |
| 21 | [`build-adv/`](build-adv/) | 빌드 도구 실습 심화 | JDK 25. 3·4편의 사내 저장소 실습은 Docker로 띄운 Nexus가 필요하다 |
| 22 | [`aa/`](aa/) | AA 산출물 실습 | JDK 25. 9편의 동기 복제 검증은 Docker가 필요하다 |
| 23 | [`infra/`](infra/) | 금융 시스템 인프라 실습 | Docker, Docker Compose. Java 코드도 컨테이너 안에서 실행한다. 3편 RAID 실습은 Lima 가상 머신이 필요하다 |
| 24 | [`legacy/`](legacy/) | 레거시 소스 전환 실습 | JDK 8, JDK 25, Docker. Maven으로 만든 레거시 프로젝트를 옮기는 실습이라 Maven 설정만 둔다 |
| 25 | [`deposit/`](deposit/) | 코어뱅킹 수신 업무 실습 | JDK 25, Docker(Oracle Database Free) |
| 26 | [`core/`](core/) | 코어뱅킹 계정계 아키텍처 실습 | JDK 25, Docker(Oracle Database Free) |
| 27 | [`docker-adv/`](docker-adv/) | Docker 실습 심화 | Docker. 실습 대부분은 `--privileged` 컨테이너 안에서 진행한다 |
| 28 | [`loan/`](loan/) | 코어뱅킹 여신 연동 실습 | JDK 25, Docker(Oracle Database Free). 통합 테스트는 Testcontainers로 Oracle을 띄운다 |
| 29 | [`gitops/`](gitops/) | GitOps로 쿠버네티스 운영 환경 만들기 | Docker, kind, kubectl, Helm. CI는 YAML 문법, kustomize 결과, `hello-app` 빌드만 확인한다 |
| 30 | [`open/`](open/) | 차세대 전환과 오픈 실습 | Docker(Oracle Database Free). 3편의 Java 이행 프로그램은 JDK 25가 필요하다. CI는 Compose와 스크립트 문법, Java 컴파일만 확인한다 |
| 31 | [`shell/`](shell/) | 셸 스크립트 실습 | Docker. 실습은 `Dockerfile` 로 만든 Rocky Linux 9 컨테이너(bash, ksh93, dash, ShellCheck)에서 진행한다. CI는 이미지 빌드와 스크립트 문법만 확인한다 |
| 32 | [`python/`](python/) | 파이썬 실습 | Docker. 실습은 `Dockerfile` 로 만든 Rocky Linux 9 컨테이너(Python 3.9)에서 표준 라이브러리만으로 진행한다. 9편은 Oracle Database Free가 필요하다. CI는 이미지 빌드와 파이썬 문법, 10편 테스트만 확인한다 |
| 33 | [`inner/`](inner/) | 채널계·정보계 연계 실습 | JDK 25, Docker(Oracle Database Free). 통합 테스트는 Testcontainers로 Oracle을 띄운다 |
| 34 | [`camel/`](camel/) | Apache Camel 실습 | JDK 8. Kafka 예제 `ch07` 을 실행할 때만 Docker가 필요하다 |
| 35 | [`kafka/`](kafka/) | Kafka 실습 | JDK 8, Docker(Kafka 3.9.2). 테스트는 브로커 없이 실행한다 |
| 36 | [`netty/`](netty/) | Netty 실습 | JDK 8. 7편의 인증서를 만들 때 OpenSSL이 필요하다 |

## 사용 방법

폴더로 들어가 그 폴더의 `README.md` 에 적힌 명령을 실행한다. Java 프로젝트 폴더에는 Gradle 설정(`build.gradle`)과 Maven 설정(`pom.xml`)이 함께 있고, 어느 쪽으로 실행해도 결과가 같다. 빌드 도구는 폴더마다 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받으므로 따로 설치하지 않는다.

```bash
git clone https://github.com/ilovecorea/dev-practice.git
cd dev-practice/test
./gradlew test    # 또는 ./mvnw test
```

폴더 하나만 받으려면 sparse checkout을 쓴다.

```bash
git clone --filter=blob:none --sparse https://github.com/ilovecorea/dev-practice.git
cd dev-practice
git sparse-checkout set test
```

## 폴더 규칙

- 폴더 이름은 시리즈 이름이다(`test`, `java`, `java-mid`, `link`, `docker`).
- 폴더마다 `README.md` 가 있고, 준비물과 실행 명령만 적는다. 설명은 블로그 글에 있다.
- 폴더는 다른 폴더에 기대지 않는다. 빌드 설정과 Wrapper를 폴더 안에 둔다.
- Java 프로젝트 폴더에는 Gradle과 Maven 설정을 함께 두고, 두 설정이 같은 테스트를 실행하게 맞춘다.
- 비밀번호, 키, 인증서 파일은 저장소에 넣지 않는다. 필요한 폴더는 `*.example` 파일과 만드는 방법을 `README.md` 에 둔다.
- 코드에 나오는 은행, 계좌, 고객은 모두 실습용으로 만든 것이다.

## 빌드 확인

GitHub Actions가 바뀐 폴더만 JDK 25로 빌드하고 테스트한다(`.github/workflows/build.yml`). 폴더 목록은 `.github/filters.yml` 에 있고, Gradle과 Maven 설정이 함께 있는 폴더는 두 도구로 한 번씩 실행한다. 기본 빌드 명령(`./gradlew build`, `./mvnw verify`)과 다른 명령을 쓰는 폴더는 `.github/ci/<폴더>.sh` 에 적는다.

## 이용 조건

[Apache License 2.0](LICENSE)을 따른다.
