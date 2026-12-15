# 빌드 도구 실습 4편: 의존성 범위와 구성

Maven의 의존성 범위(`scope`)와 Gradle의 의존성 구성(`configuration`)에 따라 의존성이 소스 컴파일, 테스트 컴파일, 테스트 실행 클래스패스와 WAR 파일 가운데 어디에 들어가는지 확인한다. 라이브러리의 의존성이 사용하는 프로젝트로 전달되는 범위와, Lombok 같은 어노테이션 프로세서의 선언도 함께 확인한다.

## 준비물

- JDK 25. 빌드 도구는 프로젝트마다 들어 있는 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다(Maven 3.10.2, Gradle 9.9.3).
- 의존성은 Maven Central에서 내려받는다(commons-lang3 3.22.0, jakarta.servlet-api 6.1.0, H2 2.5.252, JUnit 6.1.3, SLF4J 2.0.20, Lombok 1.18.48).

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `m-app` | Maven WAR 프로젝트. 네 범위(`compile`, `provided`, `runtime`, `test`)의 의존성을 하나씩 선언했다 |
| 2 | `g-app` | Gradle WAR 프로젝트. `m-app` 과 같은 `src` 를 쓰고, 네 클래스패스를 출력하는 `printClasspaths` 태스크가 있다 |
| 3 | `m-lib`, `m-consumer` | Maven 라이브러리와, 그 라이브러리 하나만 선언한 프로젝트 |
| 4 | `g-multi` | Gradle 프로젝트. 라이브러리 `lib`(`api`, `implementation`)와 그것을 사용하는 `app` |
| 5 | `g-consumer` | Maven으로 만든 `m-lib` 를 선언한 Gradle 프로젝트 |
| 6 | `m-lombok`, `g-lombok` | Lombok을 어노테이션 프로세서로 선언한 Maven, Gradle 프로젝트 |
| 7 | `errors` | 일부러 오류를 내는 소스 파일 두 개(`DbCheck.java`, `H2DriverTest.java`) |

## 실행

명령은 표의 폴더에서 실행한다.

| 순번 | 폴더 | 하는 일 | 명령 |
| --- | --- | --- | --- |
| 1 | `m-app` | 범위별 의존성 트리 | `./mvnw dependency:tree` |
| 2 | `m-app` | 클래스패스 보기(디버그 로그) | `./mvnw -X test` |
| 3 | `m-app` | WAR 파일 만들기와 `WEB-INF/lib` 확인 | `./mvnw package` 뒤 `unzip -l target/m-app-1.0.war` |
| 4 | `g-app` | 구성별 클래스패스 | `./gradlew -q printClasspaths` |
| 5 | `g-app` | 빌드와 WAR 파일 | `./gradlew build` 뒤 `unzip -l build/libs/g-app-1.0.war` |
| 6 | `m-lib` | 로컬 저장소에 설치 | `./mvnw install` |
| 7 | `m-consumer` | 전달된 의존성의 범위 | `./mvnw dependency:tree` |
| 8 | `m-consumer` | 선언하지 않고 쓰는 의존성 찾기 | `./mvnw compile dependency:analyze` |
| 9 | `g-multi` | 애플리케이션 실행(`HELLO, GRADLE` 출력) | `./gradlew :app:run` |
| 10 | `g-multi` | `app` 의 클래스패스 | `./gradlew :app:dependencies --configuration compileClasspath` |
| 11 | `g-multi` | 발행할 POM 만들기 | `./gradlew :lib:generatePomFileForMavenJavaPublication` |
| 12 | `g-consumer` | `m-lib` 가 들어간 클래스패스(6번을 먼저 실행) | `./gradlew -q printClasspaths` |
| 13 | `m-lombok` | 컴파일하고 실행(`Kim` 출력) | `./mvnw compile` 뒤 `java -cp target/classes demo.LombokMain` |
| 14 | `g-lombok` | 컴파일하고 실행(`Kim` 출력) | `./gradlew compileJava` 뒤 `java -cp build/classes/java/main demo.LombokMain` |

11번의 POM은 `g-multi/lib/build/publications/mavenJava/pom-default.xml` 에 생긴다. 6번은 홈 폴더의 로컬 저장소(`~/.m2/repository`)에 설치한다. 설치하지 않고 확인만 하려면 6, 7, 8, 12번에 `-Dmaven.repo.local=/tmp/m2` 처럼 같은 폴더를 지정한다.

`g-multi/app/build.gradle` 에는 글의 마지막 상태대로 commons-lang3가 `implementation` 으로 선언되어 있다. 10번은 이 선언이 있는 상태의 출력이라 commons-lang3가 `app` 의 컴파일 클래스패스에 보인다.

## 실패하는 예

아래 명령은 실패하는 것이 정상이다. 해 본 뒤에는 바꾼 파일을 되돌린다.

| 순번 | 폴더 | 바꿀 것 | 명령 | 기대 결과 |
| --- | --- | --- | --- | --- |
| 1 | `m-app` | `errors/DbCheck.java` 를 `src/main/java/demo/` 에 복사 | `./mvnw compile` | `DbCheck.java:[5,22] package org.h2 does not exist` |
| 2 | `m-app` | `errors/H2DriverTest.java` 를 `src/test/java/demo/` 에 복사 | `./mvnw test` | 실패하지 않는다. 테스트 세 개가 통과한다 |
| 3 | `g-app` | `errors/H2DriverTest.java` 를 `src/test/java/demo/` 에 복사 | `./gradlew test` | `compileTestJava` 가 `package org.h2 does not exist` 로 실패 |
| 4 | `g-app` | `build.gradle` 에서 `junit-platform-launcher` 줄을 지움 | `./gradlew test` | `Failed to load JUnit Platform` |
| 5 | `g-app` | `id 'war'` 를 `id 'java'` 로, `providedCompile` 을 `compileOnly` 로 바꿈 | `./gradlew test` | `createsServlet()` 가 `NoClassDefFoundError: jakarta/servlet/http/HttpServlet` 로 실패 |
| 6 | `g-multi` | `app/build.gradle` 에서 commons-lang3 줄을 지움 | `./gradlew :app:compileJava` | `package org.apache.commons.lang3 does not exist` |
| 7 | `m-lombok` | `pom.xml` 에서 `<configuration>` 부분(`annotationProcessorPaths`)을 지움 | `./mvnw compile` | `cannot find symbol` |
| 8 | `m-lombok` | `pom.xml` 에서 Lombok의 `provided` 의존성을 지움 | `./mvnw compile` | `package lombok does not exist` |
| 9 | `g-lombok` | `build.gradle` 에서 `annotationProcessor` 줄을 지움 | `./gradlew compileJava` | `cannot find symbol` |

5번의 오류 메시지 전체는 `build/test-results/test/` 의 XML 파일에 있다. 2번은 3번과 비교하려고 넣었다.

Gradle로 발행한 `lib` 를 Maven 프로젝트에서 쓰는 예는 아래 순서로 확인한다. 마지막 컴파일은 실패하는 것이 정상이다.

1. `g-multi` 에서 `./gradlew :lib:publishToMavenLocal` 을 실행한다.
2. `m-consumer` 를 다른 폴더에 복사하고, `pom.xml` 의 `m-lib` 를 `lib` 로, `Consumer.java` 의 `LibGreeter` 를 `Greeter` 로 바꾼다.
3. `./mvnw dependency:tree` 에서 commons-lang3가 `runtime` 범위로 나오고, `./mvnw compile` 은 `package org.apache.commons.lang3 does not exist` 로 실패한다.

## 자동 검사

`bash ci.sh` 는 위 명령을 래퍼로 실행하고 결과를 확인한다. 실패하는 예는 임시 폴더에 복사한 프로젝트에서 실행하고, `m-lib` 와 `lib` 는 임시 로컬 저장소에 설치하므로 이 폴더의 소스와 홈 폴더의 로컬 저장소는 바뀌지 않는다.
