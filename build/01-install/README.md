# 1편 설치와 도구·JDK 조합 확인

Maven 과 Gradle 을 설치하고, 도구 버전과 JDK 버전의 조합에 따라 빌드 결과가 어떻게 달라지는지 확인하는 예제다. Maven 3.9 에서 3.10 으로 올릴 때 달라지는 POM 검사도 함께 확인한다.

## 준비물

- JDK 25. 각 프로젝트의 래퍼(`./mvnw`, `./gradlew`)가 Maven 과 Gradle 을 내려받는다.
- 도구와 JDK 조합을 모두 확인하려면 JDK 8, 11, 21 도 함께 설치한다. 아래 명령의 `/usr/libexec/java_home` 은 macOS 명령이다.
- mise 로 Maven 과 Gradle 을 설치하려면 mise 가 필요하다. 래퍼만 쓸 때는 필요 없다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `mise.toml` | 이 폴더에서 쓸 Maven(3.10.2)과 Gradle(9.9.3) 버전 |
| 2 | `hello/` | 클래스 하나짜리 프로젝트. Groovy 빌드 파일과 POM, Gradle 9.9.3 래퍼, Maven 3.10.2 래퍼 |
| 3 | `hello-kts/` | `hello/` 와 같은 프로젝트를 Kotlin 빌드 파일로 적은 것. 래퍼는 일부러 Gradle 8.14.8 로 고정했다 |
| 4 | `dup-dependency/` | 같은 의존성을 두 번 선언한 POM. Maven 3.10.2 래퍼 |

## mise 로 설치

이 폴더에서 아래 명령을 실행하면 `mise.toml` 에 적힌 버전이 설치된다. 이전 계열은 설치만 해 둔다.

```bash
mise install
mise install maven@3.9.16 gradle@8.14.8
mvn -v
gradle -v
```

## 실행

아래 명령은 각 프로젝트 폴더에서 실행한다. JDK 를 바꾸는 명령은 `JAVA_HOME` 만 바꿔 실행한다.

| 순번 | 하는 일 | 폴더 | 명령 | 기대 결과 |
| --- | --- | --- | --- | --- |
| 1 | Gradle 9.9.3 + Java 25 빌드 | `hello/` | `./gradlew --no-daemon build` | 성공. 클래스 파일 버전 69 |
| 2 | Maven 3.10.2 + Java 25 빌드 | `hello/` | `./mvnw package` | 성공 |
| 3 | Gradle 9.9.3 + Java 11 빌드 | `hello/` | `JAVA_HOME=$(/usr/libexec/java_home -v 11) ./gradlew -q --no-daemon build` | 실패하는 것이 정상. `Gradle requires JVM 17 or later to run.` |
| 4 | Gradle 8.14.8 + Java 25 + Kotlin 빌드 파일 | `hello-kts/` | `JAVA_HOME=$(/usr/libexec/java_home -v 25) ./gradlew --no-daemon build` | 실패하는 것이 정상. 오류 내용에 Java 버전 문자열(`25.0.5.1` 등)만 나온다 |
| 5 | Gradle 8.14.8 + Java 21, 툴체인 Java 25 | `hello-kts/` | 아래 설명 | 성공. 클래스 파일 버전 69 |
| 6 | Maven 3.10.2 + Java 8 | `hello/` | `JAVA_HOME=$(/usr/libexec/java_home -v 1.8) ./mvnw -v` | Maven 이 Java 1.8 로 실행된다 |
| 7 | 중복 의존성 검사(Maven 3.10.2) | `dup-dependency/` | `./mvnw -B validate` | 실패하는 것이 정상. `must be unique ... @ line 12, column 17` |
| 8 | 검사를 끄는 옵션 | `dup-dependency/` | `./mvnw -B validate -Dmaven.resolver.validation=off` | 실패하는 것이 정상. 7번과 같은 오류 |
| 9 | 중복 의존성 검사(Maven 3.9.16) | `dup-dependency/` | `mise exec maven@3.9.16 -- mvn -B validate` | 경고를 출력하고 `BUILD SUCCESS` |

Groovy 빌드 파일을 Gradle 8.14.8 과 Java 25 로 빌드하려면, mise 로 Gradle 8.14.8 을 설치하고 `hello/` 에서 아래 명령을 실행한다. 빌드에 성공하고 클래스 파일 버전은 69 다.

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 25) mise exec gradle@8.14.8 -- gradle --no-daemon build
javap -v build/classes/java/main/demo/Hello.class | grep major
```

5번은 `hello-kts/build.gradle.kts` 에 아래 툴체인 설정을 추가한 뒤 Java 21 로 실행한다. 툴체인 설정은 저장소에 넣지 않았다.

```kotlin
java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }
```

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew --no-daemon build
```

## 자동 검사

`ci.sh` 는 JDK 25 하나로 확인할 수 있는 1, 2, 4, 7, 8번과 Maven 3.9.16 검사(9번), Groovy 빌드 파일의 Gradle 8.14.8 빌드를 실행한다. Gradle 8.14.8 과 Maven 3.9.16 은 임시 폴더에 프로젝트를 복사하고 래퍼 설정의 버전만 바꿔 실행한다.

```bash
bash ci.sh
```
