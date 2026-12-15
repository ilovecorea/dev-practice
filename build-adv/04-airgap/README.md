# 폐쇄망 빌드

인터넷에 접속할 수 없는 폐쇄망에서 Maven과 Gradle로 빌드하는 예제다. 로컬 저장소만으로 빌드하는 오프라인 모드를 확인하고, 인터넷망 Nexus의 프록시 저장소에서 파일을 내려받아 폐쇄망 Nexus의 호스티드 저장소에 올린다. 빌드 도구 배포판도 Nexus에 올리고, Wrapper가 Nexus에서 배포판을 받아 체크섬을 검사하게 한다.

## 준비물

- JDK 25. 빌드 도구는 프로젝트마다 들어 있는 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다.
- `python3`. 반입 스크립트가 쓰고, 표준 라이브러리만 쓴다.
- `curl`, `shasum`. 배포판을 받고 체크섬을 확인한다.
- Docker와 3편의 Nexus. "Nexus로 실습하기" 절에만 필요하다.

## 폴더

| 순번 | 폴더 또는 파일 | 내용 |
| --- | --- | --- |
| 1 | `export_assets.py` | Nexus 저장소의 파일을 폴더로 내려받는 스크립트 |
| 2 | `import_assets.py` | 폴더의 파일을 Nexus 호스티드 저장소에 같은 경로로 올리는 스크립트 |
| 3 | `settings.xml`, `settings-airgap.xml` | 인터넷망(`maven-public`)과 폐쇄망(`airgap-public`) 미러 설정 |
| 4 | `nexus/setup-airgap.sh` | `airgap-hosted`, `airgap-public`, `build-dist` 저장소와 역할 권한 추가 |
| 5 | `dist/fetch-dists.sh` | Maven과 Gradle 배포판을 받아 공식 체크섬과 비교 |
| 6 | `wrapper-airgap/` | 배포판 주소를 Nexus로 바꾸고 체크섬을 적은 Wrapper 설정 |
| 7 | `corp-parent/`, `corp-conventions/`, `corp-catalog/` | 기관 공통 부모 POM, convention plugin, 버전 카탈로그(3편과 같다) |
| 8 | `deposit-app/` | 업무 프로젝트. Gradle의 `settings.gradle` 은 `airgap-public` 을 쓴다 |
| 9 | `corp-egov-parent/`, `deposit-web/` | 표준프레임워크 부모 POM과 업무 프로젝트 |
| 10 | `ci.sh`, `ci/` | Nexus 없이 실행하는 자동 검사 |

## Nexus 없이 확인하기

`ci.sh` 는 Maven Central과 Gradle Plugin Portal을 쓰는 오프라인 빌드, 배포판 체크섬, Wrapper의 체크섬 검사, 툴체인 오류를 확인한다. 반입 스크립트는 `ci/test_transfer.py` 가 띄우는 작은 HTTP 서버로 확인한다. 이 서버는 Nexus의 Assets API와 파일 올리기 가운데 두 스크립트가 쓰는 부분만 흉내 낸다.

```bash
bash ci.sh
```

### 오프라인 빌드(Maven)

`ci.sh` 와 같은 순서를 손으로 실행하려면 아래 명령을 쓴다. 새 로컬 저장소(`../m2go`)에 부모 POM을 먼저 설치한다.

```bash
(cd corp-parent && ./mvnw -Dmaven.repo.local=../m2go install)
cd deposit-app
./mvnw -Dmaven.repo.local=../m2go org.apache.maven.plugins:maven-dependency-plugin:3.11.0:go-offline
./mvnw -o -Dmaven.repo.local=../m2go clean package
```

`go-offline` 은 성공하지만, `-o` 빌드는 **실패하는 것이 정상이다.** 기대 결과는 `surefire-junit-platform:jar:3.6.1 (absent)` 이다. 온라인으로 한 번 빌드한 뒤 다시 `-o` 로 빌드하면 성공한다.

```bash
./mvnw -Dmaven.repo.local=../m2go clean package
./mvnw -o -Dmaven.repo.local=../m2go clean package
```

## Nexus로 실습하기

3편의 Nexus가 `http://localhost:8081` 에서 실행 중이고, 3편의 `nexus/setup-nexus.sh` 를 실행해 두어야 한다. 3편의 2절과 4절처럼 `corp-parent`, `corp-conventions`, `corp-catalog` 를 `maven-releases` 에 배포해 둔다. 아래 명령은 순서대로 실행한다. 비밀번호는 `read -s` 로 입력받아 화면에 남기지 않는다.

### 1. 폐쇄망 저장소 만들기

```bash
bash nexus/setup-airgap.sh
```

아무것도 반입하지 않은 상태로 빌드하면 **실패하는 것이 정상이다.** 3편에서 부모 POM을 `maven-releases` 에 배포해 두었어도, 기대 결과는 `Could not find artifact org.junit:junit-bom:pom:6.1.3` 이다.

```bash
cd deposit-app
export NEXUS_USER=dev
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
./mvnw -s ../settings-airgap.xml -Dmaven.repo.local=../m2a clean package
cd ..
```

### 2. 반입 파일 내려받기와 올리기

반입용 빌드는 3편처럼 인터넷망 Nexus(`settings.xml`)로, 새 로컬 저장소와 새 Gradle 캐시를 써서 폐쇄망과 같은 명령으로 실행한다. 그다음 프록시 저장소의 파일을 내려받는다. 프록시 저장소를 읽으려면 저장소마다 읽기 권한이 필요하므로 관리자 계정으로 실행한다.

```bash
export NEXUS_USER=admin
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
python3 export_assets.py http://localhost:8081 export \
  maven-central egovframe-proxy gradle-plugins-proxy
```

배포 계정으로 `airgap-hosted` 에 올린다. 같은 명령을 두 번 실행하면 두 번째에는 모든 파일을 건너뛴다(`올림 0개`).

```bash
export NEXUS_USER=ci-deploy
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
python3 import_assets.py export http://localhost:8081/repository/airgap-hosted
python3 import_assets.py export http://localhost:8081/repository/airgap-hosted
```

### 3. 폐쇄망 저장소로 빌드

```bash
cd deposit-app
export NEXUS_USER=dev
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
./mvnw -s ../settings-airgap.xml -Dmaven.repo.local=../m2b clean package

export ORG_GRADLE_PROJECT_nexusUsername=dev
export ORG_GRADLE_PROJECT_nexusPassword="$NEXUS_PASSWORD"
GRADLE_USER_HOME=../gh1 ./gradlew clean build
cd ..
```

Gradle 프로젝트에 반입하지 않은 의존성(예: `com.google.guava:guava:33.5.0-jre`)을 더하면 **실패하는 것이 정상이다.** 기대 결과는 `Searched in the following locations:` 아래의 `airgap-public` 주소다.

### 4. 표준프레임워크 프로젝트

이 단계는 표준프레임워크 저장소(`https://maven.egovframe.go.kr/maven/`)에 접속할 수 있어야 하므로 `ci.sh` 에 넣지 않았다. 먼저 인터넷망 Nexus로 `corp-egov-parent` 를 설치하고, 폐쇄망과 같은 `clean package` 를 실행해 프록시 저장소에 파일을 모은다.

```bash
cd corp-egov-parent
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2e install
cd ../deposit-web
./mvnw -s ../settings.xml -Dmaven.repo.local=../m2e clean package
cd ..
```

기관에서 만든 `corp-egov-parent` 는 프록시 저장소에 없으므로, 폐쇄망 Nexus의 `maven-releases` 에 따로 배포한다. 이 POM에는 `distributionManagement` 가 없으므로 배포 저장소를 옵션으로 지정한다.

```bash
cd corp-egov-parent
export NEXUS_USER=ci-deploy
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
./mvnw -s ../settings.xml deploy \
  -DaltDeploymentRepository=nexus-releases::http://localhost:8081/repository/maven-releases/
cd ..
```

2절의 내려받기와 올리기를 다시 실행한 뒤 폐쇄망 저장소로 빌드한다. `corp-egov-parent` 를 배포하지 않았거나, 인터넷망에서 `clean` 을 실행하지 않아 `maven-clean-plugin` 3.4.1이 반입되지 않았으면 **실패하는 것이 정상이다.**

```bash
cd deposit-web
export NEXUS_USER=dev
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
./mvnw -s ../settings-airgap.xml -Dmaven.repo.local=../m2w clean package
cd ..
```

### 5. 빌드 도구 배포판 올리기

`fetch-dists.sh` 는 배포판을 `dist/files` 에 받고 공식 체크섬과 비교한다. 체크섬이 같을 때만 배포 계정으로 `build-dist` 저장소에 올린다.

```bash
bash dist/fetch-dists.sh
export NEXUS_USER=ci-deploy
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
curl -u "ci-deploy:$NEXUS_PASSWORD" -H 'Content-Type: application/octet-stream' \
  --upload-file dist/files/gradle-9.9.3-bin.zip \
  http://localhost:8081/repository/build-dist/gradle/gradle-9.9.3-bin.zip
curl -u "ci-deploy:$NEXUS_PASSWORD" -H 'Content-Type: application/octet-stream' \
  --upload-file dist/files/apache-maven-3.10.2-bin.zip \
  http://localhost:8081/repository/build-dist/maven/apache-maven-3.10.2-bin.zip
```

### 6. Wrapper가 Nexus에서 배포판 받기

`wrapper-airgap/` 의 두 파일로 업무 프로젝트의 Wrapper 설정을 바꾼다. 새 캐시 폴더를 지정해 배포판을 Nexus에서 받게 한다.

```bash
cd deposit-app
cp gradle/wrapper/gradle-wrapper.properties ../gradle-wrapper.properties.orig
cp .mvn/wrapper/maven-wrapper.properties ../maven-wrapper.properties.orig
cp ../wrapper-airgap/gradle-wrapper.properties gradle/wrapper/gradle-wrapper.properties
cp ../wrapper-airgap/maven-wrapper.properties .mvn/wrapper/maven-wrapper.properties
export NEXUS_USER=dev
read -s NEXUS_PASSWORD; export NEXUS_PASSWORD
GRADLE_USER_HOME=../gh2 GRADLE_OPTS="-Dgradle.wrapperUser=dev -Dgradle.wrapperPassword=$NEXUS_PASSWORD" ./gradlew clean build
MAVEN_USER_HOME=../mw1 ./mvnw -v
MVNW_USERNAME=dev MVNW_PASSWORD="$NEXUS_PASSWORD" MAVEN_USER_HOME=../mw1 ./mvnw -v
```

`./mvnw -v` 를 계정 없이 처음 실행하면 **실패하는 것이 정상이다.** 기대 결과는 `curl: Failed to fetch` 이다. 계정을 넘기면 `Apache Maven 3.10.2` 가 출력된다. 실습이 끝나면 백업한 `*.orig` 파일을 원래 자리에 복사해 Wrapper 설정을 되돌린다.

`gradle wrapper` 로 Wrapper 파일을 직접 만들 때는 `--no-validate-url` 을 붙인다. 붙이지 않으면 익명 접근을 막은 Nexus에서 주소 확인이 **실패하는 것이 정상이다.**

```bash
./gradlew wrapper --gradle-version 9.9.3 \
  --gradle-distribution-url http://localhost:8081/repository/build-dist/gradle/gradle-9.9.3-bin.zip \
  --gradle-distribution-sha256-sum 4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b \
  --no-validate-url
```
