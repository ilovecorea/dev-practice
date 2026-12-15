# 빌드 도구 실습 5편: 의존성 충돌

같은 라이브러리(`util`)의 두 버전이 함께 들어오는 프로젝트를 Maven과 Gradle로 빌드해, 두 도구가 고르는 버전과 그 결과를 비교하는 예제다.

## 준비물

- JDK 25. Maven 3.10.2와 Gradle 9.9.3은 이 폴더의 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다.
- 인터넷 연결. Maven 플러그인을 Maven Central에서 받는다.

## 실습용 로컬 저장소

실습 라이브러리는 `~/.m2/repository` 가 아니라 이 폴더의 `repo/` 에 설치한다. `.mvn/maven.config` 에 `-Dmaven.repo.local=${session.rootDirectory}/repo` 를 적어 두었으므로, 이 폴더 아래에서 `mvnw` 를 실행하면 Maven이 `repo/` 를 로컬 저장소로 쓴다. Gradle 프로젝트는 `build.gradle` 에서 같은 `repo/` 를 Maven 저장소로 읽는다. 그래서 다른 실습의 `demo` 라이브러리와 섞이지 않는다.

먼저 이 폴더에서 실습 라이브러리 7개를 설치한다.

```bash
bash install-libs.sh
```

| 순번 | 폴더 | 라이브러리 | 의존성 |
| --- | --- | --- | --- |
| 1 | `libs/util-1.0` | `demo:util:1.0` | 없음. `Util.version()` 만 있다 |
| 2 | `libs/util-2.0` | `demo:util:2.0` | 없음. `Util.hello(String)` 이 추가되었다 |
| 3 | `libs/util-3.0` | `demo:util:3.0` | 없음. `Util.version()` 을 지웠다 |
| 4 | `libs/lib-near` | `demo:lib-near:1.0` | `util:1.0` |
| 5 | `libs/lib-deep` | `demo:lib-deep:1.0` | `util:2.0` |
| 6 | `libs/lib-mid` | `demo:lib-mid:1.0` | `lib-deep:1.0` |
| 7 | `libs/lib-new` | `demo:lib-new:1.0` | `util:3.0` |

## 실행

각 프로젝트 폴더로 들어가 상위 폴더의 Wrapper(`../mvnw`, `../gradlew`)로 실행한다. 글의 `mvn`, `gradle` 명령은 `../mvnw`, `../gradlew` 로 바꿔 쓴다. 폴더 이름은 달라도 Maven 프로젝트의 artifactId는 `m-app`, Gradle 프로젝트의 이름은 `g-app` 이라 출력이 글과 같다.

### Maven의 버전 선택

`m-app` 은 `lib-near` 와 `lib-mid` 만 선언한다. Maven은 가까운 `util:1.0` 을 고르므로 실행이 `NoSuchMethodError` 로 실패하는 것이 정상이다.

```bash
cd m-app
../mvnw dependency:tree -Dverbose
../mvnw compile dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp target/classes:$(cat cp.txt) app.App
```

기대 결과는 트리의 `(demo:util:jar:2.0:compile - omitted for conflict with 1.0)` 과, `near uses util 1.0` 다음에 출력되는 `java.lang.NoSuchMethodError: 'java.lang.String util.Util.hello(java.lang.String)'` 이다.

같은 깊이의 선언 순서는 두 폴더에서 `../mvnw dependency:tree -Dverbose` 로 비교한다.

| 순번 | 폴더 | 먼저 선언한 의존성 | 선택되는 버전 |
| --- | --- | --- | --- |
| 1 | `m-order-near-first` | `lib-near` | `util:1.0` |
| 2 | `m-order-deep-first` | `lib-deep` | `util:2.0` |

### Maven의 enforcer 규칙과 버전 고정

세 폴더 모두 `m-app` 에 maven-enforcer-plugin(`requireUpperBoundDeps`, `dependencyConvergence`)을 추가했다. 각 폴더에서 `../mvnw validate` 를 실행한다.

| 순번 | 폴더 | 바꾼 점 | `../mvnw validate` 결과 |
| --- | --- | --- | --- |
| 1 | `m-app-enforcer` | 없음 | 두 규칙 모두 실패한다(실패하는 것이 정상) |
| 2 | `m-app-direct` | `util` 2.0을 직접 선언 | `requireUpperBoundDeps` 는 통과, `dependencyConvergence` 는 실패한다(실패하는 것이 정상) |
| 3 | `m-app-exclude` | `lib-near` 의 `util` 을 제외 | 두 규칙 모두 통과한다 |

`m-app-direct` 와 `m-app-exclude` 를 실행하면 `near uses util 2.0` 과 `Hello, deep` 이 출력된다. `m-app-direct` 는 `compile` 앞의 `validate` 단계에서 `dependencyConvergence` 가 실패하므로, 실행할 때는 enforcer 검사를 건너뛴다.

```bash
cd m-app-direct
../mvnw -Denforcer.skip=true compile dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp target/classes:$(cat cp.txt) app.App
```

### Gradle의 버전 선택과 버전 고정

`g-app` 은 `m-app` 과 같은 두 의존성을 선언한다. Gradle은 높은 `util:2.0` 을 골라 실행이 성공한다.

```bash
cd g-app
../gradlew dependencies --configuration runtimeClasspath
../gradlew dependencyInsight --dependency demo:util --configuration runtimeClasspath
../gradlew run
```

나머지 폴더는 `g-app` 에서 한 곳씩 바꿨다.

| 순번 | 폴더 | 바꾼 점 | 명령 | 기대 결과 |
| --- | --- | --- | --- | --- |
| 1 | `g-app-new` | `lib-mid` 대신 `lib-new`(`util:3.0`) | `../gradlew run` | `Hello, new` 다음에 `Util.version()` 의 `NoSuchMethodError` 로 실패한다(실패하는 것이 정상) |
| 2 | `g-app-fail` | `failOnVersionConflict()` | `../gradlew compileJava` | `Conflict found for module 'demo:util': between versions 2.0 and 1.0` 으로 실패한다(실패하는 것이 정상) |
| 3 | `g-app-exclude` | `lib-near` 의 `util` 을 제외 | `../gradlew dependencies --configuration runtimeClasspath` | `lib-near` 아래에 `util` 이 없다. `run` 은 성공한다 |
| 4 | `g-app-strict` | `util` 을 `strictly '1.0'` 으로 고정 | `../gradlew run` | `demo:util:2.0 -> 1.0` 이 선택되어 `NoSuchMethodError` 로 실패한다(실패하는 것이 정상) |

## 검사

`ci.sh` 는 라이브러리를 설치하고 위 명령을 모두 실행한 뒤, 선택된 버전과 출력, 일부러 실패시키는 예의 오류 문구를 확인한다.

```bash
bash ci.sh
```

## 글에서 다루고 이 폴더에 넣지 않은 것

전자정부 표준프레임워크 공통컴포넌트의 의존성 트리는 공개 저장소를 내려받아 확인한다.

```bash
git clone https://github.com/eGovFramework/egovframe-common-components.git
cd egovframe-common-components
mvn dependency:tree -Dverbose
```
