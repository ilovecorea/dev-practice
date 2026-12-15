# 빌드 도구 실습 8편: 멀티 모듈

모듈 세 개(`shop-common`, `shop-core`, `shop-app`)를 한 프로젝트로 묶어 Maven과 Gradle로 한 번에 빌드하는 예제다. `shop-app` 은 `shop-core` 에, `shop-core` 는 `shop-common` 에 의존한다.

## 준비물

- JDK 25. 빌드 도구는 폴더마다 들어 있는 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `shop` | Maven 멀티 모듈 프로젝트(`pom.xml`)와 Gradle 멀티 프로젝트 빌드(`settings.gradle`, `buildSrc`)가 함께 들어 있다 |
| 2 | `shop-egov` | `shop` 의 루트 POM이 전자정부 표준프레임워크 Boot Parent 5.1.0을 상속하게 바꾼 프로젝트다(Maven만 있음) |

`shop/shop-core/build.gradle` 은 `shop-common` 을 `api` 로 선언한 마지막 상태다. 글의 첫 번째 상태(`implementation`)는 아래 "Gradle" 절에서 바꿔 실행한다.

## Maven

`shop` 폴더에서 실행한다.

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | 전체 빌드(리액터의 빌드 순서 확인) | `./mvnw package` |
| 2 | 앱 실행 | `java -cp shop-app/target/shop-app-1.0.jar:shop-core/target/shop-core-1.0.jar:shop-common/target/shop-common-1.0.jar shop.app.Main` |
| 3 | 모듈 하나와 그 모듈이 의존하는 모듈 빌드 | `./mvnw -pl shop-app -am package` |
| 4 | 모듈 하나와 그 모듈에 의존하는 모듈 빌드 | `./mvnw -pl shop-common -amd package` |
| 5 | 모듈 하나와 앞뒤 모듈을 함께 빌드 | `./mvnw -pl shop-core -am -amd package` |
| 6 | 병렬 빌드 | `./mvnw -T 4 clean package` |

2번은 `합계: 3500원` 을 출력한다.

로컬 저장소(`~/.m2/repository`)에 shop 모듈을 설치하지 않은 상태에서 아래 명령은 실패하는 것이 정상이다. 오류 문구는 `Could not resolve dependencies for project demo:shop-app:jar:1.0` 이다.

```bash
./mvnw clean
./mvnw -pl shop-app package          # 리액터에 shop-app 만 들어 있다
cd shop-app && ../mvnw package       # 모듈 폴더에서 빌드해도 같다
```

컴파일 오류와 `-rf` 안내를 보려면 `shop-core/src/main/java/shop/core/Cart.java` 의 `total.plus(price)` 를 `total.plus(price, price)` 로 바꾸고 `./mvnw package` 를 실행한다. `shop-core` 가 `FAILURE`, `shop-app` 이 `SKIPPED` 로 끝나고 `mvn <args> -rf :shop-core` 안내가 출력된다. 확인한 뒤에는 원래대로 되돌린다.

`./mvnw package -rf :shop-core` 는 `shop-common` 을 리액터에 넣지 않으므로, 로컬 저장소에 `shop-common` 이 설치되어 있어야 성공한다. 설치하지 않았으면 `Could not resolve dependencies for project demo:shop-core:jar:1.0` 오류로 실패한다. `./mvnw install` 로 설치한 뒤에는 `-rf` 와 `-pl shop-app` 만 쓴 빌드도 성공한다.

## Gradle

`shop` 폴더에서 실행한다.

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | 등록된 프로젝트 확인 | `./gradlew -q projects` |
| 2 | 전체 빌드 | `./gradlew build` |
| 3 | 앱 실행 | `./gradlew -q :shop-app:run` |
| 4 | 프로젝트 하나와 그 프로젝트가 의존하는 프로젝트의 `jar` | `./gradlew :shop-app:build` |
| 5 | 4번에 더해 의존하는 프로젝트의 `build` 까지 | `./gradlew :shop-app:buildNeeded` |
| 6 | 프로젝트 하나와 그 프로젝트에 의존하는 프로젝트의 `build` | `./gradlew :shop-common:buildDependents` |
| 7 | 병렬 빌드 | `./gradlew --parallel build` |

Gradle 9.9.3에서는 5번과 6번을 실행하면 두 태스크가 Gradle 10에서 없어질 예정이라는 사용 중단(deprecated) 경고가 출력된다. 빌드는 성공한다.

`implementation` 과 `api` 의 차이를 보려면 `shop-core/build.gradle` 을 아래 내용으로 바꾸고 `./gradlew build` 를 실행한다. `shop-app` 의 컴파일이 `Main.java:3: error: package shop.common does not exist` 로 실패하는 것이 정상이다. 확인한 뒤에는 원래대로 되돌린다.

```groovy
plugins {
    id 'shop.java-conventions'
}

dependencies {
    implementation project(':shop-common')
}
```

## 표준프레임워크 저장소가 필요한 명령

`shop-egov` 는 표준프레임워크 Boot Parent를 표준프레임워크 저장소(`https://maven.egovframe.go.kr/maven/`)에서 받는다. 이 저장소에 접속할 수 있는 환경에서 실행한다.

```bash
cd shop-egov
./mvnw package
cd shop-core
../mvnw help:effective-pom    # egovframe.boot.starter.version 이 5.1.0 으로 나온다
```

## 전체 확인

`ci.sh` 는 위 명령을 모두 실행하고 결과가 글과 같은지 확인한다. 로컬 Maven 저장소는 임시 폴더를 쓰므로 `~/.m2/repository` 에 shop 모듈을 설치하지 않는다.

```bash
bash ci.sh            # 표준프레임워크 저장소가 필요 없는 단계만
EGOV=1 bash ci.sh     # shop-egov 도 함께
```
