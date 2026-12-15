# 빌드 도구 실습 심화 2편: 공통 빌드 설정

여러 프로젝트가 같은 빌드 설정을 쓰도록 Maven의 기관 공통 부모 POM과 Gradle의 convention plugin, 버전 카탈로그를 만들어 저장소에 넣고, 업무 프로젝트가 가져다 쓰는 예제다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다(Maven 3.10.2, Gradle 9.9.3).
- 인터넷 연결. Maven Central과 Gradle Plugin Portal에서 의존성과 플러그인을 받는다.
- JDK 21(선택). enforcer 규칙 위반과 Gradle 툴체인 변경을 확인할 때만 쓴다.

## 폴더

| 순번 | 폴더 | 도구 | 내용 |
| --- | --- | --- | --- |
| 1 | `corp-parent/` | Maven | 기관 공통 부모 POM(`com.example.build:corp-parent:1.0.0`) |
| 2 | `corp-conventions/` | Gradle | convention plugin(`corp.java-conventions` 1.0.0) |
| 3 | `corp-catalog/` | Gradle | 버전 카탈로그(`com.example.build:corp-catalog:1.0.0`) |
| 4 | `deposit-app/` | Maven, Gradle | 업무 프로젝트. `pom.xml` 은 `corp-parent` 를, `build.gradle` 은 convention plugin과 카탈로그를 쓴다 |
| 5 | `corp-egov-parent/` | Maven | 표준프레임워크 Boot Parent를 상속하는 기관 공통 부모 POM |
| 6 | `deposit-web/` | Maven | `corp-egov-parent` 를 상속하는 업무 프로젝트 |

공통 설정을 먼저 저장소에 넣어야 업무 프로젝트를 빌드할 수 있다. Maven은 로컬 저장소(`~/.m2/repository`)에 설치하고, Gradle은 이 폴더의 `repo/` 를 Maven 저장소로 써서 배포한다. `repo/` 는 `gradle publish` 를 실행하면 생긴다.

## Maven 실행

부모 POM을 설치한 뒤 업무 프로젝트를 빌드한다. 업무 프로젝트의 POM에는 플러그인이 없지만, 부모 POM의 enforcer 플러그인이 실행되고 테스트 1건이 통과한다.

```bash
cd corp-parent
./mvnw install
cd ../deposit-app
./mvnw clean package
```

상속된 값은 `deposit-app/` 에서 확인한다. 첫 명령은 `25` 를, 둘째 명령은 `21` 을 출력한다.

```bash
./mvnw -q help:evaluate -Dexpression=maven.compiler.release -DforceStdout
./mvnw -q help:evaluate -Dexpression=maven.compiler.release -DforceStdout -Djava.version=21
```

JDK 21로 빌드하면 실패하는 것이 정상이다. 아래 경로는 macOS에 Temurin 21을 설치한 경우다.

```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home ./mvnw package
```

| 순번 | 명령 | 기대 결과 |
| --- | --- | --- |
| 1 | 위 명령 | `RequireJavaVersion failed` 와 `not in the allowed range [25,)` 로 실패 |
| 2 | 위 명령에 `clean` 과 `-Denforcer.skip` 추가 | `Skipping Rule Enforcement.` 뒤 `release version 25 not supported` 로 실패 |

자식 POM의 플러그인 설정 병합은 `deposit-app/pom.xml` 의 `</dependencies>` 다음에 글의 `<build>` 블록(`bannedDependencies` 규칙)을 넣고 `./mvnw validate` 로 확인한다. `<rules>` 에 붙인 속성에 따라 실행되는 규칙이 아래처럼 달라진다. 확인한 뒤에는 POM을 되돌린다.

| 순번 | `<rules>` 의 속성 | 실행되는 규칙 |
| --- | --- | --- |
| 1 | 없음 | BannedDependencies, RequireMavenVersion, RequireJavaVersion |
| 2 | `combine.children="append"` | RequireMavenVersion, RequireJavaVersion, BannedDependencies |
| 3 | `combine.self="override"` | BannedDependencies |

부모 POM 버전 올리기는 `corp-parent/pom.xml` 의 버전을 `1.1.0` 으로 바꿔 `./mvnw install` 한 뒤 `deposit-app/` 에서 확인한다. `update-parent` 는 `pom.xml` 의 `<parent>` 버전을 1.1.0으로 바꾸고, 바꾸기 전 파일을 `pom.xml.versionsBackup` 으로 남긴다.

```bash
./mvnw org.codehaus.mojo:versions-maven-plugin:2.21.0:display-parent-updates
./mvnw org.codehaus.mojo:versions-maven-plugin:2.21.0:update-parent
```

## Gradle 실행

convention plugin과 버전 카탈로그를 `repo/` 에 배포한 뒤 업무 프로젝트를 빌드한다.

```bash
cd corp-conventions
./gradlew publish
cd ../corp-catalog
./gradlew publish
cd ../deposit-app
./gradlew clean build --console=plain
./gradlew buildEnvironment
```

글에서 파일을 고쳐 가며 확인한 예는 아래와 같다. 확인한 뒤에는 파일을 되돌린다.

| 순번 | 고칠 곳 | 명령 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | `deposit-app/build.gradle` 끝에 툴체인 21 블록 추가 | `./gradlew clean build` | 클래스 파일의 `major version` 이 69에서 65로 바뀜(JDK 21 필요) |
| 2 | `deposit-app/build.gradle` 의 `dependencies` 에 `implementation 'com.example.build:corp-conventions:1.0.0'` 추가 | `./gradlew build` | `Could not find com.example.build:corp-conventions:1.0.0.` 로 실패하는 것이 정상 |
| 3 | `deposit-app/settings.gradle` 의 `dependencyResolutionManagement` 에 `repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS` 추가 | `./gradlew help` | `repository 'MavenRepo' was added by plugin 'corp.java-conventions'` 로 실패하는 것이 정상 |
| 4 | 3번에 이어 convention plugin의 `repositories` 블록을 지우고 버전을 `1.1.0` 으로 바꿔 `./gradlew publish`, 업무 프로젝트의 플러그인 버전도 `1.1.0` 으로 수정 | `./gradlew clean build` | 성공 |
| 5 | `deposit-app/settings.gradle` 의 `pluginManagement` 에 `includeBuild('../corp-conventions')` 추가, `build.gradle` 의 플러그인에서 버전 삭제 | `./gradlew clean build --console=plain` | `:corp-conventions:` 태스크가 먼저 실행된 뒤 성공 |

클래스 파일의 버전은 `javap -v -cp build/classes/java/main app.Greeting | grep major` 로 확인한다. Gradle이 JDK 21을 찾지 못하면 `-Porg.gradle.java.installations.paths=<JDK 21 경로>` 를 붙인다.

## 표준프레임워크 Boot Parent 예

`egovframe-boot-starter-parent` 5.1.0은 Maven Central에 없고 표준프레임워크 저장소(`https://maven.egovframe.go.kr/maven/`)에만 있다. 그래서 이 예는 표준프레임워크 저장소에 접속할 수 있어야 실행되고, `ci.sh` 에서는 실행하지 않는다.

```bash
cd corp-egov-parent
./mvnw install
cd ../deposit-web
./mvnw package
./mvnw -q help:evaluate -Dexpression=maven.compiler.release -DforceStdout
```

마지막 명령은 `21` 을 출력한다. 업무 프로젝트 POM에는 저장소를 적지 않았지만, Maven은 `corp-egov-parent` 에 적힌 `egovframe` 저장소에서 Boot Parent를 내려받는다. 로컬 저장소의 `org/egovframe/boot/egovframe-boot-starter-parent` 만 지우고 `./mvnw package` 를 다시 실행하면 `Downloading from egovframe` 줄로 확인할 수 있다.

## 검사

`bash ci.sh` 는 폴더를 임시 폴더에 복사한 뒤 위 명령과 고쳐 가며 확인한 예를 차례로 실행한다. 원본 폴더에는 `repo/` 가 생기지 않는다. Maven 로컬 저장소는 `~/.m2` 대신 `build/ci-m2` 를 쓴다. JDK 21이 없으면 JDK 21이 필요한 단계만 건너뛴다. 표준프레임워크 Boot Parent 예는 실행하지 않는다.
