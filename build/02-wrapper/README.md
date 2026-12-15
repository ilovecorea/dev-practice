# 2편 래퍼로 도구 버전 고정

Maven 래퍼(`mvnw`)와 Gradle 래퍼(`gradlew`)로 빌드 도구의 버전을 프로젝트에 고정하는 예제다. 두 래퍼의 설정 파일에는 배포 파일의 SHA-256 체크섬을 추가했고, Gradle 프로젝트에는 데몬이 사용할 JDK 버전(25)을 `gradle/gradle-daemon-jvm.properties` 로 고정했다.

## 준비물

- JDK 25. 래퍼가 Maven 3.10.2 와 Gradle 9.9.3 을 내려받으므로 Maven 과 Gradle 을 따로 설치하지 않아도 된다.
- 인터넷 연결. 래퍼가 배포 파일을, Gradle 이 Foojay 플러그인을 내려받는다.
- 데몬 JVM 설정을 확인하려면 JDK 17 도 함께 설치한다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `maven-hello/` | Maven 3.10.2 래퍼(`only-script` 종류, 체크섬 포함)와 최소 POM |
| 2 | `gradle-hello/` | Gradle 9.9.3 래퍼(체크섬 포함), Foojay 플러그인, 데몬 JVM 설정 |

두 폴더에는 `.gitattributes` 가 있다. 이 파일이 저장소 맨 위에 있으면 `mvnw` 와 `gradlew` 의 줄바꿈 문자를 LF 로 고정한다.

## 실행

| 순번 | 하는 일 | 폴더 | 명령 | 기대 결과 |
| --- | --- | --- | --- | --- |
| 1 | Maven 래퍼 버전 확인 | `maven-hello/` | `./mvnw -v` | `Apache Maven 3.10.2`, `Maven home` 이 `~/.m2/wrapper/dists/apache-maven-3.10.2/...` |
| 2 | Maven 래퍼 빌드 | `maven-hello/` | `./mvnw package` | 성공 |
| 3 | Gradle 래퍼 빌드 | `gradle-hello/` | `./gradlew build` | 처음 실행하면 Gradle 9.9.3 을 내려받은 뒤 성공 |
| 4 | 데몬 JVM 확인 | `gradle-hello/` | `JAVA_HOME=$(/usr/libexec/java_home -v 17) ./gradlew -v` | `Launcher JVM` 은 17, `Daemon JVM` 은 `Compatible with Java 25 ... (from gradle/gradle-daemon-jvm.properties)` |
| 5 | 래퍼 JAR 확인 | `gradle-hello/` | 아래 명령 | 두 값이 같다 |
| 6 | 래퍼 파일의 Git 모드 확인 | 저장소 안 | `git ls-files -s mvnw gradlew` | `100755` |

5번은 Gradle 팀이 공개한 래퍼 JAR 의 체크섬과 저장소의 래퍼 JAR 를 비교한다.

```bash
curl -sL https://services.gradle.org/distributions/gradle-9.9.3-wrapper.jar.sha256; echo
shasum -a 256 gradle/wrapper/gradle-wrapper.jar
```

### Maven 배포 파일의 SHA-256 구하기

Maven 팀은 SHA-256 체크섬을 공개하지 않는다. 공개된 SHA-512 로 내려받은 파일을 확인한 뒤 SHA-256 을 계산한다. 계산한 값은 `maven-hello/.mvn/wrapper/maven-wrapper.properties` 의 `distributionSha256Sum` 과 같다.

```bash
U=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.10.2/apache-maven-3.10.2-bin.zip
curl -sO $U
curl -s $U.sha512; echo
shasum -a 512 apache-maven-3.10.2-bin.zip
shasum -a 256 apache-maven-3.10.2-bin.zip
```

### 일부러 실패시키는 명령

아래 명령은 실패하는 것이 정상이다. 저장소의 파일을 바꾸므로, 폴더를 복사한 뒤 복사본에서 실행한다.

| 순번 | 하는 일 | 바꾸는 곳과 명령 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | Maven 체크섬 불일치 | `distributionSha256Sum` 을 한 글자 바꾸고 `MAVEN_USER_HOME=$(mktemp -d) ./mvnw -v` | `Error: Failed to validate Maven distribution SHA-256, your Maven distribution might be compromised.` |
| 2 | Gradle 체크섬 불일치 | `distributionSha256Sum` 을 한 글자 바꾸고 `GRADLE_USER_HOME=$(mktemp -d) ./gradlew build` | `Verification of Gradle distribution failed!` 와 함께 `Expected checksum`, `Actual checksum` 이 출력된다 |
| 3 | 체크섬 없이 Gradle 버전 바꾸기 | `./gradlew :wrapper --gradle-version 9.9.2` | `gradle-wrapper.properties contains distributionSha256Sum property, but the wrapper configuration does not have one.` 설정 파일은 바뀌지 않는다 |
| 4 | CRLF 로 바꾼 `mvnw` | `perl -pi -e 's/\n/\r\n/' mvnw` 뒤 `./mvnw -v` | `bad interpreter: /bin/sh^M` |
| 5 | Foojay 플러그인 없이 데몬 JVM 설정 | `settings.gradle` 에서 `plugins` 블록을 지우고 `./gradlew updateDaemonJvm --jvm-version=25` | `No toolchain download repositories configured` |

1, 2번에서 `MAVEN_USER_HOME` 과 `GRADLE_USER_HOME` 을 빈 폴더로 바꾸는 이유는, 두 래퍼가 배포 파일을 새로 내려받을 때만 체크섬을 확인하기 때문이다. 이미 풀어 둔 배포 파일이 있으면 틀린 체크섬으로도 실행된다.

### 래퍼 버전 바꾸기

아래 명령은 실패하지 않지만 결과를 확인해야 한다. 복사본에서 실행한다.

```bash
# Maven: 체크섬을 넘기지 않으면 distributionSha256Sum 줄이 사라진다.
./mvnw wrapper:wrapper -Dmaven=3.9.16
cat .mvn/wrapper/maven-wrapper.properties
```

Gradle 래퍼 JAR 와 스크립트까지 새 버전으로 바꾸려면 `wrapper` 태스크를 두 번 실행한다. 첫 번째 실행은 설정 파일의 버전만 바꾸고, 두 번째 실행이 새 버전의 Gradle 로 래퍼 파일을 바꾼다.

```bash
SUM=$(curl -sL https://services.gradle.org/distributions/gradle-9.9.3-bin.zip.sha256)
./gradlew :wrapper --gradle-version 9.9.3 --gradle-distribution-sha256-sum $SUM
./gradlew :wrapper --gradle-version 9.9.3 --gradle-distribution-sha256-sum $SUM
```

## 자동 검사

`ci.sh` 는 위의 실행 명령과 실패시키는 명령을 임시 폴더의 복사본에서 실행하고 결과를 확인한다. 래퍼 버전 바꾸기는 Gradle 8.14.8 래퍼로 내렸다가 9.9.3 으로 다시 올려, 래퍼 JAR 가 두 번째 실행에서 바뀌는지 확인한다. Git 모드 확인(6번)은 저장소 밖에서 실행하므로 대신 실행 권한을 확인한다.

```bash
bash ci.sh
```
