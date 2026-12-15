# 빌드 도구 실습 심화 1편: 플러그인

Maven과 Gradle의 플러그인으로 빌드에 작업을 추가하고, 빌드 정보 파일(`build-info.properties`)을 만드는 플러그인을 두 도구로 직접 만드는 예제다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다(Maven 3.10.2, Gradle 9.9.3).
- 인터넷 연결. Maven Central과 Gradle Plugin Portal에서 의존성과 플러그인을 받는다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `hello/` | 실습 프로젝트. `pom.xml` 과 `build.gradle` 이 함께 있고, `buildSrc/` 에 Gradle 플러그인(`demo.buildinfo`)이 있다 |
| 2 | `buildinfo-maven-plugin/` | 직접 만드는 Maven 플러그인(`buildinfo:write` 골) |

## Maven 실행

`hello/pom.xml` 은 `buildinfo-maven-plugin` 을 쓰므로, 플러그인을 먼저 로컬 저장소에 설치한다.

```bash
cd buildinfo-maven-plugin
./mvnw install
unzip -p target/buildinfo-maven-plugin-1.0.jar META-INF/maven/plugin.xml | grep -E '<goalPrefix>|<goal>|<phase>'
```

그다음 `hello/` 에서 빌드하고 실행한다. `target/lib` 에 의존성 JAR 파일 두 개가, `target/classes/build-info.properties` 에 `version=1.0` 과 `team=deposit` 이 생긴다.

```bash
cd hello
./mvnw clean package
ls target/lib
java -cp 'target/hello-1.0.jar:target/lib/*' app.Main
cat target/classes/build-info.properties
```

나머지 명령은 `hello/` 에서 실행한다.

| 순번 | 하는 일 | 명령 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | 플러그인의 골 목록 | `./mvnw help:describe -Dplugin=dependency` | 골 29개 |
| 2 | 골 하나의 설정과 기본 단계 | `./mvnw help:describe -Dplugin=dependency -Dgoal=copy-dependencies -Ddetail` | `Bound to phase: process-sources` |
| 3 | 명령에서 골 실행 | `./mvnw dependency:copy-dependencies` | `default-cli` 로 실행되어 `target/dependency` 로 복사 |
| 4 | execution 설정으로 실행 | `./mvnw dependency:copy-dependencies@copy-libs` | `target/lib` 로 복사 |
| 5 | POM에 없는 플러그인 실행 | `./mvnw versions:display-dependency-updates` | 그날의 최신 플러그인 버전으로 실행 |
| 6 | 플러그인 버전 고정 | `./mvnw org.codehaus.mojo:versions-maven-plugin:2.21.0:display-dependency-updates` | `commons-text 1.14.0 -> 1.15.0` |
| 7 | 명령의 값보다 POM 값이 먼저 | `./mvnw buildinfo:write -Dbuildinfo.team=x` | 파일의 `team` 은 `deposit` 그대로 |
| 8 | Javadoc 플러그인의 기본 단계 | `./mvnw help:describe -Dplugin=javadoc -Dgoal=jar -Ddetail` | `Bound to phase: package` |

5번과 6번에 나오는 새 버전은 실행하는 날 Maven Central에 있는 최신 버전이므로, 글과 다를 수 있다.

글에서 POM을 고쳐 가며 확인한 예는 아래와 같다. 확인한 뒤에는 POM을 되돌린다.

- `copy-libs` execution의 `<phase>package</phase>` 를 지우고 `./mvnw clean compile` 을 실행하면, `copy-dependencies` 가 컴파일보다 먼저 실행된다.
- `maven-dependency-plugin` 블록을 `<pluginManagement>` 로 옮기고 `./mvnw package` 를 실행하면, `copy-dependencies` 가 실행되지 않고 `target/lib` 도 생기지 않는다.
- `maven-dependency-plugin` 의 버전을 `3.99.0` 으로 바꾸고 빌드하면 실패하는 것이 정상이다. 오류 메시지는 `Could not find artifact org.apache.maven.plugins:maven-dependency-plugin:jar:3.99.0` 이다.

## Gradle 실행

`hello/` 에서 빌드하고 실행한다. Gradle은 `buildSrc/` 를 먼저 빌드해 `demo.buildinfo` 플러그인을 적용한다.

```bash
cd hello
./gradlew clean build --console=plain
ls build/lib
java -cp 'build/libs/hello-1.0.jar:build/lib/*' app.Main
cat build/resources/main/build-info.properties
```

| 순번 | 하는 일 | 명령 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | 다시 빌드 | `./gradlew build --console=plain` | `writeBuildInfo UP-TO-DATE` |
| 2 | 태스크를 등록한 플러그인 | `./gradlew help --task writeBuildInfo` | `registered by plugin 'demo.buildinfo'` |
| 3 | 의존성의 새 버전 | `./gradlew dependencyUpdates` | `commons-text [1.14.0 -> 1.15.0]` |
| 4 | 플러그인과 그 의존성 | `./gradlew buildEnvironment` | `gradle-versions-plugin:0.67.0` 과 Kotlin 표준 라이브러리 |

글에서 `build.gradle` 을 고쳐 가며 확인한 예는 아래와 같다. 확인한 뒤에는 `build.gradle` 을 되돌린다.

- `buildInfo` 블록의 `team` 을 `'loan'` 으로 바꾸고 빌드하면 `writeBuildInfo` 가 다시 실행된다.
- `io.github.ben-manes.versions` 의 버전을 `'0.99.0'` 으로 바꾸고 `./gradlew help` 를 실행하면 실패하는 것이 정상이다. 오류 메시지는 `Plugin [id: 'io.github.ben-manes.versions', version: '0.99.0'] was not found` 다.
- 플러그인을 `id 'com.github.ben-manes.versions' version '0.53.0'` 으로 바꾸고 `./gradlew dependencyUpdates --warning-mode all` 을 실행하면 `This will fail with an error in Gradle 10` 경고가 나온다. 버전만 `0.67.0` 으로 올리면 ID가 바뀌었다는 경고만 나온다.

## 검사

`bash ci.sh` 는 위 명령과 POM, `build.gradle` 을 고쳐 가며 확인한 예를 모두 실행한다. 고치는 예는 임시 폴더에 복사해 실행하므로 원본 파일은 바뀌지 않는다. Maven 로컬 저장소는 `~/.m2` 대신 `build/ci-m2` 를 쓴다.
