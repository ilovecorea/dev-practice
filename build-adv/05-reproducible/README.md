# 재현 가능한 빌드와 의존성 잠금

같은 소스를 두 번 빌드해 JAR의 SHA-256 체크섬이 같은지 확인하고, 체크섬을 바꾸는 요인(파일 권한, 빌드 시각을 넣는 리소스, 플러그인 버전)을 확인하는 예제다. 버전 범위와 `1.+` 로 선언한 의존성이 새 버전 배포 뒤에 바뀌는 것을 확인하고, Gradle 의존성 잠금과 동적 버전 금지로 버전을 고정한다.

## 준비물

- JDK 25. 빌드 도구는 프로젝트마다 들어 있는 Wrapper(`./mvnw` 는 Maven 3.10.2, `./gradlew` 는 Gradle 9.9.3)가 내려받는다.
- 인터넷 연결. 플러그인과 Commons Text를 Maven Central과 Gradle 플러그인 포털에서 받는다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `repro-app` | 클래스 하나와 리소스 파일 하나만 있는 앱. `pom.xml` 과 `build.gradle` 이 함께 있다 |
| 2 | `rate-util` | 자기 버전 문자열을 돌려주는 실습 라이브러리(Maven). 1.0.0과 1.1.0을 차례로 배포한다 |
| 3 | `lock-app` | `rate-util` 을 버전 범위(`pom.xml`)와 `1.+`(`build.gradle`)로 쓰는 앱 |

`rate-util` 은 사내 Nexus 대신 이 폴더의 `build/repo`(파일 저장소)에 배포한다. `lock-app` 의 두 빌드 설정은 기본으로 이 저장소에서 `rate-util` 을 찾는다. 명령은 모두 이 폴더에서 시작한다.

## 재현 가능한 빌드

`repro-app` 에서 같은 소스를 두 번 빌드해 체크섬을 비교한다. 두 값이 같아야 한다.

```bash
cd repro-app
./mvnw -B clean package && shasum -a 256 target/repro-app-1.0.0.jar
./mvnw -B clean package && shasum -a 256 target/repro-app-1.0.0.jar
zipinfo target/repro-app-1.0.0.jar
./gradlew clean jar && shasum -a 256 build/libs/repro-app-1.0.0.jar
./gradlew clean jar && shasum -a 256 build/libs/repro-app-1.0.0.jar
```

`zipinfo` 출력의 파일 시각은 모두 `80-Feb-01 00:00` 이다. `chmod 600 src/main/resources/app.properties` 로 원본 파일의 권한을 바꾸면 Maven의 JAR는 체크섬이 달라지고(JAR 안의 권한이 `-rw-------`), Gradle의 JAR는 그대로다. 확인한 뒤에는 `chmod 644` 로 되돌린다.

`maven-artifact-plugin` 으로 재현성 문제가 있는 플러그인을 점검한다. 결과는 `No known issue in 6 plugins` 다. 이 골은 문제를 찾아도 `[ERROR]` 를 출력할 뿐 종료 코드가 0이므로, 결과는 로그로 확인한다.

```bash
./mvnw -B org.apache.maven.plugins:maven-artifact-plugin:3.7.0:check-buildplan
```

배포한 JAR와 다시 빌드한 JAR를 비교할 때는 Nexus 대신 파일 저장소를 써도 된다. 아래 명령은 `../build/ref-repo` 에 배포한 뒤, 새 로컬 저장소로 다시 빌드해 비교한다. 결과는 `rebuild comparison result: 2 files match` 다.

```bash
./mvnw -B clean deploy -DaltDeploymentRepository=ref::file://$PWD/../build/ref-repo
./mvnw -B -Dmaven.repo.local=$PWD/../build/m2-compare clean verify \
  org.apache.maven.plugins:maven-artifact-plugin:3.7.0:compare \
  -Dreference.repo=ref::file://$PWD/../build/ref-repo
cd ..
```

비교하기 전에 `app.properties` 의 권한을 600으로 바꾸면 `1 files match, 1 differ` 와 함께 빌드가 실패한다. 실패하는 것이 정상이다.

## 버전 범위와 의존성 잠금

`rate-util` 1.0.0을 배포하고, 의존성 트리와 Gradle 잠금 파일을 만든다. 트리에는 `rate-util:jar:1.0.0` 이 나오고, `gradle.lockfile` 에는 `com.example.lock:rate-util:1.0.0=…` 줄이 생긴다.

```bash
(cd rate-util && ./mvnw -B -Dmaven.repo.local=$PWD/../build/m2-lib deploy -DaltDeploymentRepository=filerepo::file://$PWD/../build/repo)
cd lock-app
./mvnw -B org.apache.maven.plugins:maven-dependency-plugin:3.11.0:tree
./gradlew dependencies --write-locks
cat gradle.lockfile
./gradlew run -q
cd ..
```

`rate-util/pom.xml` 의 `<version>` 을 1.1.0으로 고쳐 다시 배포한 뒤 확인한다.

```bash
(cd rate-util && ./mvnw -B -Dmaven.repo.local=$PWD/../build/m2-lib clean deploy -DaltDeploymentRepository=filerepo::file://$PWD/../build/repo)
cd lock-app
./mvnw -B org.apache.maven.plugins:maven-dependency-plugin:3.11.0:tree
./mvnw -U -B org.apache.maven.plugins:maven-dependency-plugin:3.11.0:tree
./gradlew run -q --refresh-dependencies
./gradlew dependencies --update-locks com.example.lock:rate-util --refresh-dependencies
./gradlew run -q
```

결과는 아래와 같다.

| 순번 | 명령 | 결과 |
| --- | --- | --- |
| 1 | `-U` 없이 트리 확인 | `rate-util:jar:1.0.0` (로컬 저장소의 메타데이터를 다시 받지 않음) |
| 2 | `-U` 를 붙여 트리 확인 | `rate-util:jar:1.1.0` |
| 3 | 잠금 파일이 있는 상태에서 `run` | `rate-util 1.0.0` |
| 4 | `--update-locks` 뒤 `run` | `rate-util 1.1.0` |

`rate-util` 은 앱과 다른 로컬 저장소(`build/m2-lib`)로 배포한다. 같은 로컬 저장소를 쓰면 `deploy` 가 로컬 저장소에도 1.1.0을 설치하므로, 1번에서도 1.1.0이 나온다.

일부러 실패시키는 명령은 아래와 같다. 모두 실패하는 것이 정상이다.

| 순번 | 하는 일 | 기대 오류 |
| --- | --- | --- |
| 1 | `build.gradle` 에 `implementation 'org.apache.commons:commons-text:1.15.0'` 을 추가하고 `./gradlew compileJava` | `Resolved 'org.apache.commons:commons-text:1.15.0' which is not part of the dependency lock state` |
| 2 | 잠금 파일은 1.0.0, `build.gradle` 은 `rate-util:1.1.0` 으로 선언하고 `./gradlew compileJava` | `Constraint path: … 'com.example.lock:rate-util:{strictly 1.0.0}' because of the following reason: Dependency version enforced by Dependency Locking` |
| 3 | `./mvnw -B -Pban-dynamic validate` | `Dependency com.example.lock:rate-util:jar:1.1.0 (compile) is referenced with a banned dynamic version [1.0,2.0)` |
| 4 | `./gradlew compileJava -PbanDynamic` | `Could not resolve com.example.lock:rate-util:1.+: Resolution strategy disallows usage of dynamic versions` |

3번의 enforcer 규칙은 `pom.xml` 의 `ban-dynamic` 프로필에, 4번의 `failOnDynamicVersions()` 는 `build.gradle` 의 `banDynamic` 속성 조건 안에 넣었다. 이 프로젝트는 일부러 동적 버전을 쓰므로 규칙을 늘 켜 두면 다른 실습이 돌지 않기 때문이다. Gradle은 의존성 잠금과 동적 버전 금지를 함께 켜면 `Both dependency locking and fail on dynamic versions are enabled` 오류를 내므로, `-PbanDynamic` 을 붙이면 잠금을 끄고 금지만 켠다.

## 사내 Nexus를 쓸 때

3편의 Nexus에 배포해 실습하려면 저장소 주소만 바꾼다. Nexus는 이 폴더의 `ci.sh` 에 들어 있지 않다.

```bash
(cd rate-util && ./mvnw -B deploy -DaltDeploymentRepository=nexus::http://localhost:8081/repository/maven-releases/)
cd lock-app
./mvnw -B -Drepo.url=http://localhost:8081/repository/maven-public/ org.apache.maven.plugins:maven-dependency-plugin:3.11.0:tree
./gradlew run -q -PrepoUrl=http://localhost:8081/repository/maven-public/
```

배포 계정은 `~/.m2/settings.xml` 의 `<server>` 에 `id` 를 `nexus` 로 적는다. 이 폴더에는 계정 파일을 두지 않는다.

## 다른 버전과 비교

Maven 3.9와 Gradle 8에서 달라지는 점은 `ci.sh` 로 확인하지 않는다. 직접 비교하려면 아래와 같이 한다.

- Maven 3.9.16은 `project.build.outputTimestamp` 가 기본 POM에 없어, 빌드할 때마다 체크섬이 달라진다. `repro-app/pom.xml` 의 주석에 있는 `<project.build.outputTimestamp>` 줄을 `properties` 에 넣으면 같아진다.
- Gradle 8.14.8은 압축 파일의 시각과 순서를 고정하지 않는다. `repro-app/build.gradle` 의 주석에 있는 `preserveFileTimestamps = false` 와 `reproducibleFileOrder = true` 를 켜면 같아진다. 파일 권한은 고정되지 않는다.
- `JAVA_HOME` 을 Temurin 21로 바꿔 Maven으로 빌드하면 `MANIFEST.MF` 의 `Build-Jdk-Spec` 이 21이 되어 체크섬이 달라진다.

## 한 번에 검사

`ci.sh` 는 위의 명령을 임시 폴더의 사본에서 모두 실행하고, 체크섬과 출력 문구가 기대와 같은지 확인한다. 소스 폴더는 바꾸지 않는다.

```bash
bash ci.sh
```
