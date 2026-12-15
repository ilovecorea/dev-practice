# Nexus 사내 저장소

Nexus Repository Community Edition으로 사내 저장소를 만들고, Maven과 Gradle이 모든 의존성과 플러그인을 Nexus 그룹 저장소(`maven-public`)에서 받게 하는 예제다. 2편의 공통 빌드 설정(부모 POM, convention plugin, 버전 카탈로그)을 Nexus에 배포하고, 업무 프로젝트가 Nexus에서 받아 빌드한다.

## 준비물

- JDK 25. 빌드 도구는 프로젝트마다 들어 있는 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다.
- Docker. Nexus 컨테이너를 실행한다.
- `curl`, `python3`. Nexus 설정 스크립트가 쓴다.

## 폴더

| 순번 | 폴더 또는 파일 | 내용 |
| --- | --- | --- |
| 1 | `nexus/run-nexus.sh` | Nexus 컨테이너 실행 |
| 2 | `nexus/setup-nexus.sh` | 관리자 비밀번호 변경, EULA 동의, 프록시 저장소, 그룹 멤버, 역할과 계정 생성 |
| 3 | `settings.xml` | 모든 요청을 `maven-public` 으로 보내는 Maven 미러와 계정 설정 |
| 4 | `corp-parent/` | 기관 공통 부모 POM. 배포 주소(`distributionManagement`)를 더했다 |
| 5 | `deposit-app/` | 업무 프로젝트. Maven(`pom.xml`)과 Gradle(`settings.gradle`, `build.gradle`) 설정이 함께 있다 |
| 6 | `corp-conventions/` | Gradle convention plugin `corp.java-conventions` |
| 7 | `corp-catalog/` | Gradle 버전 카탈로그 `corp-catalog` |
| 8 | `corp-egov-parent/`, `deposit-web/` | 표준프레임워크 Boot Parent를 상속하는 부모 POM과 업무 프로젝트 |
| 9 | `ci.sh`, `ci/` | Nexus 없이 실행하는 자동 검사 |

## Nexus 없이 확인하기

`ci.sh` 는 Maven Central과 Gradle Plugin Portal로 빌드되는지, Gradle이 Nexus에 접속하기 전에 내는 오류 문구가 맞는지 확인한다. Nexus 주소가 적힌 `settings.gradle` 은 고치지 않고, `ci/central-repos.init.gradle` 초기화 스크립트로 저장소만 바꿔 빌드한다.

```bash
bash ci.sh
```

## Nexus로 실습하기

아래 명령은 Nexus가 `http://localhost:8081` 에서 실행 중이어야 한다. 순서대로 실행한다.

### 1. Nexus 실행과 초기 설정

`setup-nexus.sh` 는 새 관리자 비밀번호, EULA 동의 여부(`yes`), `dev` 와 `ci-deploy` 계정의 비밀번호를 차례로 묻는다. EULA 내용을 출력하므로, 읽고 동의할 때만 `yes` 를 입력한다.

```bash
bash nexus/run-nexus.sh
bash nexus/setup-nexus.sh
```

### 2. 부모 POM 배포(Maven)

계정은 환경 변수로 넘긴다. 비밀번호는 `read -s` 로 입력받아 화면에 남기지 않는다. 로컬 저장소를 새 폴더(`../m2`)로 지정해 모든 파일을 Nexus에서 받는다.

```bash
cd corp-parent
export NEXUS_USER=dev
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2 deploy
```

`dev` 계정은 배포 권한이 없으므로 **실패하는 것이 정상이다.** 기대 결과는 `HTTP Status: 403` 이다.

```bash
export NEXUS_USER=ci-deploy
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2 deploy
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2 deploy
```

첫 번째 배포는 `BUILD SUCCESS` 로 끝난다. 두 번째 배포는 `maven-releases` 의 배포 정책 `ALLOW_ONCE` 때문에 **실패하는 것이 정상이다.** 기대 결과는 `HTTP Status: 409` 이다.

### 3. 업무 프로젝트 빌드(Maven)

```bash
cd ../deposit-app
export NEXUS_USER=dev
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2b clean package
```

빌드 로그의 `Downloaded from` 줄이 모두 `nexus` 인지 확인한다.

### 4. convention plugin과 버전 카탈로그 배포(Gradle)

Gradle은 `ORG_GRADLE_PROJECT_` 로 시작하는 환경 변수를 프로젝트 속성으로 읽는다.

```bash
cd ../corp-conventions
export ORG_GRADLE_PROJECT_nexusUsername=ci-deploy
read -s ORG_GRADLE_PROJECT_nexusPassword; export ORG_GRADLE_PROJECT_nexusPassword
./gradlew publish
cd ../corp-catalog
./gradlew publish
```

같은 명령을 다시 실행하면 **실패하는 것이 정상이다.** 기대 결과는 `Received status code 409 from server` 와 `redeploy is not allowed` 이다.

### 5. 업무 프로젝트 빌드(Gradle)

Gradle 캐시 폴더를 새 폴더로 지정해 모든 파일을 Nexus에서 받는다.

```bash
cd ../deposit-app
export ORG_GRADLE_PROJECT_nexusUsername=dev
read -s ORG_GRADLE_PROJECT_nexusPassword; export ORG_GRADLE_PROJECT_nexusPassword
GRADLE_USER_HOME=../gradle-home ./gradlew clean build --info
```

비밀번호를 틀리게 넣으면 **실패하는 것이 정상이다.** 기대 결과는 `Received status code 401 from server: Unauthorized` 이다.

### 6. 표준프레임워크 프로젝트 빌드(Maven)

`corp-egov-parent` 에 적힌 표준프레임워크 저장소로 가는 요청도 미러를 거쳐 Nexus로 간다.

```bash
cd ../corp-egov-parent
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2e install
cd ../deposit-web
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2e clean package
```

### 정리

실습이 끝나면 컨테이너와 볼륨을 지운다. 볼륨을 지우면 Nexus의 설정과 보관한 파일이 모두 지워진다.

```bash
docker rm -f nexus
docker volume rm nexus-data
```
