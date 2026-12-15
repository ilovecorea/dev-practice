# 빌드 도구 실습 7편: 테스트와 패키징

Maven과 Gradle로 테스트를 실행하고, `java -jar` 로 실행할 수 있는 JAR 파일을 만드는 예제다. 의존성 포함 JAR 파일(maven-shade-plugin, Shadow 플러그인)과 Spring Boot 실행 JAR 파일을 만들고, 같은 경로의 서비스 파일(`META-INF/services/greet.Greeter`)이 어떻게 되는지 확인한다.

## 준비물

- JDK 25. 빌드 도구는 폴더마다 들어 있는 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다.
- `unzip`. JAR 파일 안의 매니페스트 파일과 서비스 파일을 볼 때 쓴다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `greet-libs` | 실습 라이브러리 `greet-api`, `greet-ko`, `greet-en`. 앱 프로젝트보다 먼저 로컬 저장소에 설치한다 |
| 2 | `hello-app` | 테스트 실행, 테스트 건너뛰기, 메인 클래스가 없는 JAR 파일 |
| 3 | `hello-app-main` | 매니페스트 파일에 메인 클래스만 지정한 JAR 파일 |
| 4 | `hello-app-shade` | 서비스 파일을 합치지 않은 의존성 포함 JAR 파일 |
| 5 | `hello-app-shade-merged` | 서비스 파일을 합친 의존성 포함 JAR 파일 |
| 6 | `hello-boot` | Spring Boot 4.2.0 실행 JAR 파일 |
| 7 | `egov-boot` | 전자정부 표준프레임워크 Boot Parent 5.1.0으로 만든 실행 JAR 파일(Maven만 있음) |

2~5번 폴더는 같은 소스 코드에 빌드 설정만 한 단계씩 바꾼 것이다. 글에서는 한 프로젝트의 설정을 고쳐 가며 실습했다.

## 실습 라이브러리 설치

앱 프로젝트는 `demo:greet-ko:1.0`, `demo:greet-en:1.0` 을 로컬 Maven 저장소(`~/.m2/repository`)에서 찾는다. 먼저 설치한다.

```bash
cd greet-libs
./mvnw install
```

Gradle로 설치하려면 `./gradlew publishToMavenLocal` 을 실행한다. 둘 가운데 하나만 실행하면 된다.

## 테스트 실행(hello-app)

| 순번 | 하는 일 | Maven | Gradle |
| --- | --- | --- | --- |
| 1 | 테스트 실행 | `./mvnw test` | `./gradlew test` |
| 2 | 테스트 실행만 건너뛰기 | `./mvnw clean package -DskipTests` | `./gradlew build -x test` |
| 3 | 테스트 컴파일까지 건너뛰기 | `./mvnw clean package -Dmaven.test.skip=true` | `./gradlew build -x test` |
| 4 | 테스트 하나만 실행 | `./mvnw test -Dtest='CalculatorTest#add'` | `./gradlew test --tests 'app.CalculatorTest.add'` |

테스트 결과는 Maven이 `target/surefire-reports` 에, Gradle이 `build/test-results/test` 와 `build/reports/tests/test/index.html` 에 남긴다.

테스트를 일부러 실패시키려면 `src/test/java/app/CalculatorTest.java` 의 `assertEquals(3, …)` 를 `assertEquals(4, …)` 로 바꾼다. 아래 두 명령은 실패하는 것이 정상이다.

```bash
./mvnw package          # CalculatorTest.add:11 expected: <4> but was: <3>, target 에 JAR 파일이 없다
rm -rf build && ./gradlew build   # :jar 가 :test 보다 먼저 실행되어, 빌드가 실패해도 build/libs/hello-app-1.0.jar 가 남는다
```

확인한 뒤에는 `assertEquals(3, …)` 로 되돌린다.

메인 클래스를 지정하지 않은 JAR 파일은 실행되지 않는다. 아래 명령은 `기본 Manifest 속성이 없습니다`(영어 환경에서는 `no main manifest attribute`) 오류로 실패하는 것이 정상이다.

```bash
./mvnw clean package -DskipTests
java -jar target/hello-app-1.0.jar
```

## 실행 JAR 파일

폴더마다 아래 명령으로 JAR 파일을 만들고 실행한다. 서비스 파일은 `unzip -p <JAR 파일> META-INF/services/greet.Greeter` 로 본다.

| 순번 | 폴더 | Maven | Gradle | 실행 결과 |
| --- | --- | --- | --- | --- |
| 1 | `hello-app-main` | `./mvnw clean package -DskipTests` 다음 `java -jar target/hello-app-1.0.jar` | `./gradlew jar` 다음 `java -jar build/libs/hello-app-1.0.jar` | `NoClassDefFoundError: greet/Greeter` 로 실패하는 것이 정상이다 |
| 2 | `hello-app-shade` | `./mvnw clean package -DskipTests` 다음 `java -jar target/hello-app-1.0.jar` | `./gradlew shadowJar` 다음 `java -jar build/libs/hello-app-1.0-all.jar` | 한국어 인사말만 출력된다. Maven은 `overlapping resource` 경고를 출력하고, Gradle은 경고가 없다 |
| 3 | `hello-app-shade-merged` | 2번과 같다 | 2번과 같다 | 한국어와 영어 인사말이 모두 출력된다 |
| 4 | `hello-boot` | `./mvnw package` 다음 `java -jar target/hello-boot-1.0.jar` | `./gradlew build` 다음 `java -jar build/libs/hello-boot-1.0.jar` | 한국어와 영어 인사말이 모두 출력된다 |

`hello-app-shade-merged` 의 `build.gradle` 에서 `duplicatesStrategy = DuplicatesStrategy.INCLUDE` 줄을 지우고 `./gradlew shadowJar` 를 실행하면, `mergeServiceFiles()` 가 있어도 서비스 파일에 한 줄만 남는다.

Maven의 shade 플러그인은 폴더에 `dependency-reduced-pom.xml` 을 만든다. 빌드 결과물이므로 지워도 된다.

## 표준프레임워크 저장소가 필요한 명령

`egov-boot` 는 표준프레임워크 Boot Parent를 표준프레임워크 저장소(`https://maven.egovframe.go.kr/maven/`)에서 받는다. 이 저장소에 접속할 수 있는 환경에서 실행한다. 실습 라이브러리 설치는 필요 없다.

```bash
cd egov-boot
./mvnw package
java -jar target/egov-boot-1.0.jar   # 마지막 줄에 Spring Boot 3.5.16 이 출력된다
```

## 전체 확인

`ci.sh` 는 위 명령을 모두 실행하고 결과가 글과 같은지 확인한다. 로컬 Maven 저장소는 임시 폴더를 쓰므로 `~/.m2/repository` 에 실습 라이브러리를 설치하지 않는다.

```bash
bash ci.sh            # 표준프레임워크 저장소가 필요 없는 단계만
EGOV=1 bash ci.sh     # egov-boot 도 함께
```
