# 빌드 도구 실습 3편: 생명주기와 태스크

클래스 하나, 리소스 파일 하나, JUnit 테스트 하나로 이루어진 `hello` 프로젝트를 Maven과 Gradle로 빌드한다. 같은 `src` 폴더를 두 도구가 그대로 빌드하고, Maven은 결과물을 `target/` 에, Gradle은 `build/` 에 만든다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다(Maven 3.10.2, Gradle 9.9.3).
- 플러그인 버전 비교(아래 4번)에만 Maven 3.9.16을 따로 설치한다.

## 실행

명령은 모두 `hello/` 폴더에서 실행한다.

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | `package` 단계가 속한 생명주기의 단계와 연결된 골 보기 | `./mvnw help:describe -Dcmd=package` |
| 2 | Maven으로 JAR 만들기(테스트 포함) | `./mvnw package` |
| 3 | 플러그인 버전을 고정한 POM으로 빌드 | `./mvnw -f pom-pinned.xml package` |
| 4 | Maven 3.9.16의 기본 플러그인 버전 보기 | `mvn package`(3.9.16으로 실행) |
| 5 | Gradle로 빌드(테스트 포함) | `./gradlew build --console=plain` |
| 6 | 태스크 의존 관계 보기 | `./gradlew build --task-graph` |
| 7 | 테스트 없이 JAR만 만들기 | `./gradlew clean jar --console=plain` |
| 8 | 실행할 수 있는 태스크 목록 | `./gradlew tasks` |
| 9 | 로컬 저장소(`~/.m2/repository`)에 설치 | `./gradlew publishToMavenLocal` |

`pom.xml` 에는 일부러 플러그인 버전을 적지 않았다. 그래서 2번은 Maven 3.10.2의 기본 플러그인 버전으로 실행되고, 4번은 Maven 3.9.16의 기본값으로 실행된다. `pom-pinned.xml` 은 `pluginManagement` 로 네 플러그인의 버전을 고정한 POM이라, 어느 Maven 버전으로 실행해도 같은 버전의 플러그인을 쓴다.

`build.gradle` 에는 "로컬 저장소에 설치" 절에서 추가하는 `maven-publish` 플러그인과 `publishing` 블록이 이미 들어 있다. 그래서 8번 목록에 `Publishing tasks` 가 나온다. 플러그인을 추가하기 전 상태를 보려면 두 곳을 지우고 실행한다. 9번은 실제 홈 폴더의 로컬 저장소에 설치하므로, 설치하지 않고 확인만 하려면 `-Dmaven.repo.local=/tmp/m2` 처럼 다른 폴더를 지정한다.

## 다시 빌드할 때의 동작

| 순번 | 하는 일 | 기대 결과 |
| --- | --- | --- |
| 1 | `./mvnw package` 를 한 번 더 실행 | `Nothing to compile` 이 두 번 나오고, 테스트는 다시 실행된다 |
| 2 | `touch src/main/java/demo/Hello.java` 뒤 `./mvnw package` | 소스와 테스트 소스를 모두 다시 컴파일한다 |
| 3 | `./gradlew build --console=plain` 을 한 번 더 실행 | 모든 태스크가 `UP-TO-DATE` 다 |
| 4 | `touch src/main/java/demo/Hello.java` 뒤 `./gradlew build` | 모든 태스크가 `UP-TO-DATE` 다 |
| 5 | `Hello.java` 의 `"Hello, "` 를 다른 문자열로 바꾼 뒤 `./gradlew build --console=plain` | 실패하는 것이 정상이다. `compileJava` 만 다시 실행되고 `compileTestJava` 는 `UP-TO-DATE`, `test` 는 `FAILED` 다 |

5번을 해 본 뒤에는 `Hello.java` 를 되돌린다.

## 자동 검사

`bash ci.sh` 는 위 명령을 래퍼로 실행하고 출력에 기대한 줄이 있는지 확인한다. 5번의 실패하는 빌드는 임시 폴더에 복사한 프로젝트에서 실행하므로 `hello/` 의 소스는 바뀌지 않는다.
