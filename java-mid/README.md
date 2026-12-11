# Java 실습 중급

Java 25의 람다, 스트림, 날짜와 시간, 파일, 테스트, 빌드 설정, 모듈, HTTP 클라이언트, 스레드를 편별 예제로 실행해 보는 프로젝트입니다. 예제는 네 종류입니다.

| 순번 | 폴더 | 내용 | 실행 방법 |
| --- | --- | --- | --- |
| 1 | `src/main/java/com/example/javamid/chNN` | 그대로 실행되는 예제. 클래스마다 `main` 이 있습니다 | Gradle 또는 Maven |
| 2 | `errors/chNN` | 일부러 컴파일 오류나 경고를 내는 예제. 빌드에 들어가지 않습니다 | 테스트가 컴파일해 메시지를 확인 |
| 3 | `versions/chNN` | Java 8, 11, 17, 21, 25에서 결과가 다른 예제 | `versions/run.sh` |
| 4 | `scripts/ch06`, `scripts/ch07`, `scripts/ch08` | 빌드 도구 없이 실행하는 JUnit, 빌드 설정 표본 프로젝트, 모듈 | 폴더 안의 스크립트 |

`chNN` 의 숫자는 편 번호입니다(`ch03` 은 3편). 6편의 JUnit 테스트는 `src/test/java/com/example/javamid/ch06` 에 있습니다.

## 준비물

- JDK 25
- 버전 비교 예제(`versions/`)까지 실행하려면 JDK 8, 11, 17, 21도 필요합니다. 없는 버전은 건너뜁니다.
- `scripts/ch07/discount` 는 JDK 17을 툴체인으로 씁니다.

## 실행

Gradle과 Maven 설정이 함께 들어 있습니다. 둘 가운데 하나만 쓰면 됩니다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 전체 빌드와 테스트 | `./gradlew build` | `./mvnw verify` |
| 2 | 테스트만 | `./gradlew test` | `./mvnw test` |
| 3 | 예제 하나 실행 | `./gradlew -q run -Pexample=ch03.Grouping` | `./mvnw -q compile exec:java -Dexample=ch03.Grouping` |
| 4 | 인자를 주고 실행 | `./gradlew -q run -Pexample=ch10.Pool --args=10` | `./mvnw -q compile exec:java -Dexample=ch10.Pool -Dexec.args=10` |

테스트는 세 가지를 확인합니다.

- `ExampleOutputTest` 는 예제마다 `main` 을 실행해, 출력이 `src/test/resources/expected/chNN/예제이름.txt` 와 같은지 봅니다.
- `CompileErrorTest` 는 `errors/` 의 파일을 컴파일해, 옆에 있는 `.expected` 파일의 메시지가 나오는지 봅니다.
- `ch06` 의 테스트 네 개는 6편에서 다루는 JUnit 6 사용법 그대로입니다.

스레드 이름, 걸린 시간, 임시 경로처럼 실행할 때마다 달라지는 출력은 기대 출력 파일에 이렇게 적었습니다.

- `re:` 로 시작하는 줄은 정규식입니다. 같은 자리의 출력 줄 전체가 정규식과 맞아야 합니다.
- 첫 줄이 `#unordered` 이면 줄의 순서를 보지 않습니다. 여러 스레드가 함께 출력하는 예제에 씁니다.

9편의 HTTP 예제는 외부 주소를 쓰지 않습니다. 예제마다 `ch09.MockServer` 를 빈 포트에 띄우고 끝나면 닫습니다. 글처럼 서버를 8080 포트에 따로 띄우려면 `./gradlew -q run -Pexample=ch09.MockServer` 를 실행합니다.

테스트는 30초쯤 걸립니다. 스레드 예제 가운데 1초씩 기다리는 작업이 여럿 있습니다.

### 빌드할 때 나오는 안내

아래 메시지는 예제가 일부러 내는 것입니다.

- `ch02/ValueBased.java` 의 `[identity]` 경고: `Optional` 을 `synchronized` 의 잠금 객체로 쓴 예제입니다.
- `ch09/Legacy.java` 의 `uses or overrides a deprecated API` 안내: `new URL(String)` 을 쓴 예제입니다.
- `ch10/Legacy.java` 의 `[removal]` 경고: `Thread.stop()` 을 호출한 예제입니다.
- 테스트 중 표준 오류에 나오는 `IllegalStateException: execute 작업 실패` 스택 트레이스: `ch10.Fail` 예제의 출력입니다.

### 테스트에 넣지 않은 예제

- `ch10.NoShutdown` 은 스레드 풀을 종료하지 않아 프로그램이 끝나지 않는 예제입니다. 직접 실행한 뒤 Ctrl+C 로 종료합니다.
- `ch12.TenThousand` 는 테스트에서 `virtual 10000` 으로만 실행합니다. `pool` 은 50초쯤 걸리고 `platform` 은 스레드 수 상한에 걸려 오류로 끝납니다.

## 6편의 JUnit을 빌드 도구 없이 실행

`scripts/ch06/run.sh` 는 JUnit Console Launcher JAR를 Maven Central에서 내려받아, `javac` 와 `java` 명령만으로 테스트를 실행합니다. 일부러 실패하는 테스트(`FailDemoTest`, `MemberNestedTest` 의 `largePrice`)가 들어 있습니다.

```bash
scripts/ch06/run.sh
```

## 7편의 빌드 설정 표본 프로젝트

`scripts/ch07/discount` 에는 Java 버전과 관련된 설정을 적은 `pom.xml`, `toolchains.xml`, `build.gradle.kts` 가 있습니다. 이 폴더의 Wrapper로 실행합니다. `toolchains.xml` 의 JDK 경로는 macOS에 설치한 Temurin 기준이므로, 다른 환경에서는 고친 뒤 실행합니다.

```bash
./mvnw -f scripts/ch07/discount/pom.xml -t scripts/ch07/discount/toolchains.xml test
```

```bash
./gradlew -p scripts/ch07/discount test
```

## 8편의 모듈

`scripts/ch08/modules/run.sh` 는 모듈 두 개를 컴파일하고 실행합니다. `jlink` 를 붙이면 런타임 이미지도 만듭니다. `scripts/ch08/jdeps/run.sh` 는 일반 JAR가 쓰는 JDK 모듈을 `jdeps` 로 찾아 런타임 이미지를 만듭니다.

```bash
scripts/ch08/modules/run.sh jlink
```

```bash
scripts/ch08/jdeps/run.sh
```

`Peek.java` 와 `Words.java` 는 파일 맨 위 주석에 실행 명령이 적혀 있습니다.

## 버전 비교 예제

`versions/run.sh` 는 예제를 버전별 JDK로 컴파일하고 실행해, `expected.<버전>` 파일의 줄이 출력에 있는지 확인합니다. 전체를 실행하면 3분쯤 걸립니다.

```bash
versions/run.sh
```

```bash
versions/run.sh ch03
```

JDK 위치는 `JAVA_HOME_8`, `JAVA_HOME_11`, `JAVA_HOME_17`, `JAVA_HOME_21`, `JAVA_HOME_25` 환경 변수로 지정합니다. macOS에서는 지정하지 않아도 `/usr/libexec/java_home` 으로 찾습니다. 오류 메시지는 JDK의 패치 버전에 따라 달라질 수 있습니다. `versions/ch07/SourceTarget` 은 Java 25로 컴파일한 클래스를 Java 8로 실행하므로 JDK 8이 있어야 합니다.
