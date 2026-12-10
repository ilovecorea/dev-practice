# Java 실습 초급

Java 25의 문법을 편별 예제로 실행해 보는 프로젝트입니다. 예제는 세 종류입니다.

| 순번 | 폴더 | 내용 | 실행 방법 |
| --- | --- | --- | --- |
| 1 | `src/main/java/com/example/java/chNN` | 그대로 실행되는 예제. 클래스마다 `main` 이 있습니다 | Gradle 또는 Maven |
| 2 | `errors/chNN` | 일부러 컴파일 오류나 경고를 내는 예제. 빌드에 들어가지 않습니다 | 테스트가 컴파일해 메시지를 확인 |
| 3 | `versions/chNN` | Java 8, 11, 17, 21, 25에서 결과가 다른 예제 | `versions/run.sh` |
| 4 | `scripts/ch04` | `java 파일.java` 로 바로 실행하는 소스 파일 | `java` 명령 |

`chNN` 의 숫자는 편 번호입니다(`ch05` 는 5편). 1~3편은 설치와 버전 선택을 다루므로 코드가 없습니다.

## 준비물

- JDK 25
- 버전 비교 예제(`versions/`)까지 실행하려면 JDK 8, 11, 17, 21도 필요합니다. 없는 버전은 건너뜁니다.

## 실행

Gradle과 Maven 설정이 함께 들어 있습니다. 둘 가운데 하나만 쓰면 됩니다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 전체 빌드와 테스트 | `./gradlew build` | `./mvnw verify` |
| 2 | 테스트만 | `./gradlew test` | `./mvnw test` |
| 3 | 예제 하나 실행 | `./gradlew -q run -Pexample=ch05.CharArithmetic` | `./mvnw -q compile exec:java -Dexample=ch05.CharArithmetic` |

테스트는 두 가지를 확인합니다.

- `ExampleOutputTest` 는 예제마다 `main` 을 실행해, 출력이 `src/test/resources/expected/chNN/예제이름.txt` 와 같은지 봅니다.
- `CompileErrorTest` 는 `errors/` 의 파일을 컴파일해, 옆에 있는 `.expected` 파일의 메시지가 나오는지 봅니다.

`RawType.java` 를 컴파일할 때 나오는 `uses unchecked or unsafe operations` 안내는 raw 타입 예제가 일부러 내는 것입니다.

## 4편의 소스 파일 실행

`scripts/ch04` 로 이동해 `java` 명령으로 실행합니다. 파일마다 맨 위 주석에 명령이 적혀 있습니다.

```bash
cd scripts/ch04
java Hello.java
java Prog.java
java Main.java
echo "Kim" | java Ask.java
./hello a b
```

`hello` 의 첫 줄에는 macOS에 설치한 Temurin 25의 `java` 경로가 적혀 있습니다. 다른 환경에서는 그 경로를 고치거나 `java --source 25 hello a b` 로 실행합니다.

## 버전 비교 예제

`versions/run.sh` 는 예제를 버전별 JDK로 컴파일하고 실행해, `expected.<버전>` 파일의 줄이 출력에 있는지 확인합니다.

```bash
versions/run.sh
```

```bash
versions/run.sh ch05
```

JDK 위치는 `JAVA_HOME_8`, `JAVA_HOME_11`, `JAVA_HOME_17`, `JAVA_HOME_21`, `JAVA_HOME_25` 환경 변수로 지정합니다. macOS에서는 지정하지 않아도 `/usr/libexec/java_home` 으로 찾습니다. 오류 메시지는 JDK의 패치 버전에 따라 달라질 수 있습니다.
