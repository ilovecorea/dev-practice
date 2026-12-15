# 빌드 도구 실습 6편: BOM

BOM(Bill of Materials)을 Maven의 `import` 범위와 Gradle의 `platform`, `enforcedPlatform`, Spring 의존성 관리 플러그인으로 가져와, 어느 곳의 버전이 선택되는지 비교하는 예제다. 전자정부 표준프레임워크의 보안 백포팅 버전(`-egov.2`)이 BOM 순서에 따라 바뀌는 예도 들어 있다.

## 준비물

- JDK 25. Maven 3.10.2와 Gradle 9.9.3은 이 폴더의 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다.
- 인터넷 연결. Maven Central, Gradle 플러그인 포털, 표준프레임워크 Maven 저장소(`https://maven.egovframe.go.kr/maven/`)에서 내려받는다.

## 실습용 로컬 저장소

실습 라이브러리와 BOM은 `~/.m2/repository` 가 아니라 이 폴더의 `repo/` 에 설치한다. `.mvn/maven.config` 에 `-Dmaven.repo.local=${session.rootDirectory}/repo` 를 적어 두었으므로, 이 폴더 아래에서 `mvnw` 를 실행하면 Maven이 `repo/` 를 로컬 저장소로 쓴다. Gradle 프로젝트는 `build.gradle` 에서 같은 `repo/` 를 Maven 저장소로 읽는다.

먼저 이 폴더에서 실습 라이브러리 5개와 BOM 2개를 설치한다. 라이브러리는 5편과 같은 내용이다.

```bash
bash install-libs.sh
```

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `libs/util-1.0`, `libs/util-2.0` | `demo:util` 의 두 버전. 2.0에만 `Util.hello(String)` 이 있다 |
| 2 | `libs/lib-near` | `util:1.0` 에 의존한다 |
| 3 | `libs/lib-deep`, `libs/lib-mid` | `lib-mid` 가 `lib-deep` 을 거쳐 `util:2.0` 에 의존한다 |
| 4 | `libs/demo-bom` | `util` 을 2.0으로 정하는 BOM |
| 5 | `libs/old-bom` | `util` 을 1.0으로 정하는 BOM |

## 실행

각 프로젝트 폴더로 들어가 상위 폴더의 Wrapper(`../mvnw`, `../gradlew`)로 실행한다. `egov/` 아래 폴더는 `../../mvnw`, `../../gradlew` 로 실행한다. 글의 `mvn`, `gradle` 명령은 이 Wrapper로 바꿔 쓴다.

### Maven에서 버전이 정해지는 순서

`m-app` 으로 시작하는 폴더는 모두 `lib-near`(`util:1.0`)와 `lib-mid`(`util:2.0`)를 선언하고, BOM과 버전을 적는 곳만 다르다. 각 폴더에서 아래 명령을 실행한다.

```bash
../mvnw dependency:tree -Dverbose
../mvnw compile dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp target/classes:$(cat cp.txt) app.App
```

| 순번 | 폴더 | 설정 | 선택되는 버전 | 실행 결과 |
| --- | --- | --- | --- | --- |
| 1 | `m-app` | `demo-bom` import | `util:2.0` | 성공 |
| 2 | `m-app-project-dm` | 프로젝트 `dependencyManagement` 에 `util:1.0`, 그다음 `demo-bom` import | `util:1.0` | `NoSuchMethodError`(실패하는 것이 정상) |
| 3 | `m-app-old-first` | `old-bom`, `demo-bom` 순서로 import | `util:1.0` | `NoSuchMethodError`(실패하는 것이 정상) |
| 4 | `m-app-demo-first` | `demo-bom`, `old-bom` 순서로 import | `util:2.0` | 성공 |
| 5 | `m-app-direct` | `old-bom` import, 의존성에 `util:2.0` 직접 선언 | `util:2.0` | 성공 |
| 6 | `m-app-old-bom` | `old-bom` 만 import | `util:1.0` | `NoSuchMethodError`(실패하는 것이 정상) |

버전 생략은 두 폴더에서 `../mvnw dependency:tree` 로 확인한다. `m-app-version` 은 `demo:util:jar:2.0:compile` 을 출력한다. BOM을 지운 `m-app-no-bom` 은 `'dependencies.dependency.version' for demo:util:jar is missing. @ line 19, column 17` 로 실패하는 것이 정상이다.

### Gradle의 platform, enforcedPlatform, 의존성 관리 플러그인

각 폴더에서 아래 명령을 실행한다. `run` 은 소스가 있는 폴더에서만 실행한다.

```bash
../gradlew dependencies --configuration runtimeClasspath
../gradlew dependencyInsight --dependency demo:util --configuration runtimeClasspath
../gradlew run
```

| 순번 | 폴더 | 설정 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | `g-app` | `platform(demo-bom)`, `lib-near` | `demo:util:1.0 -> 2.0`, 선택 이유 `By constraint` 와 `By conflict resolution` |
| 2 | `g-app-old-bom` | `platform(old-bom)`, `lib-near`, `lib-mid` | `demo:util:1.0 -> 2.0 (c)`. `run` 은 성공한다 |
| 3 | `g-app-version` | `platform(demo-bom)`, 버전 없는 `demo:util` | `demo:util -> 2.0` |
| 4 | `g-app-no-bom` | BOM 없이 버전 없는 `demo:util` | `../gradlew compileJava` 가 `Could not find demo:util:.` 로 실패한다(실패하는 것이 정상) |
| 5 | `g-app-enforced` | `enforcedPlatform(old-bom)`, `lib-near`, `lib-mid` | `demo:util:2.0 -> 1.0`, 선택 이유 `Forced`. `run` 이 `NoSuchMethodError` 로 실패한다(실패하는 것이 정상) |
| 6 | `g-app-spring-dm` | 의존성 관리 플러그인 1.1.7, `mavenBom 'demo:old-bom:1.0'` | `demo:util:1.0 (selected by rule)`. `run` 이 `NoSuchMethodError` 로 실패한다(실패하는 것이 정상) |

### 팀 BOM 만들기

`team-bom` 은 Gradle의 `java-platform` 플러그인으로 만든 BOM이다. 올린 BOM을 Maven 프로젝트 `m-team` 에서 가져온다.

```bash
cd team-bom
../gradlew publish
cd ../m-team
../mvnw dependency:tree -Dverbose
```

`repo/demo/team-bom/1.0/` 에 `team-bom-1.0.pom` 과 `team-bom-1.0.module` 이 생기고, `m-team` 의 트리에는 `demo:lib-near:jar:1.0` 과 `demo:util:jar:2.0:compile (version managed from 1.0)` 이 출력된다.

### 표준프레임워크의 BOM 순서

`egov/` 의 일곱 폴더는 `spring-webmvc` 를 버전 없이 선언하고, 표준프레임워크 POM과 다른 BOM을 가져오는 방법만 다르다. Maven 폴더는 `../../mvnw dependency:tree` 로, Gradle 폴더는 `../../gradlew dependencyInsight --dependency org.springframework:spring-webmvc --configuration runtimeClasspath` 로 확인한다.

| 순번 | 폴더 | BOM 적용 방법 | 선택되는 버전 |
| --- | --- | --- | --- |
| 1 | `egov/m-web-parent` | Web Parent POM만 상속 | `6.2.19-egov.2` |
| 2 | `egov/m-web-parent-boot` | Web Parent POM 상속, `spring-boot-dependencies` import | `6.2.19` |
| 3 | `egov/m-web-parent-order` | Web Parent POM 상속, `egovframe-rte-root` 와 `spring-boot-dependencies` 를 이 순서로 import | `6.2.19-egov.2` |
| 4 | `egov/m-boot-parent` | Boot Parent POM만 상속 | `6.2.19-egov.2` |
| 5 | `egov/g-platform` | `platform` 으로 두 BOM | `6.2.19` |
| 6 | `egov/g-enforced` | `egovframe-rte-root` 는 `enforcedPlatform`, `spring-boot-dependencies` 는 `platform` | `6.2.19-egov.2` |
| 7 | `egov/g-spring-dm` | Spring Boot 플러그인 3.5.16과 의존성 관리 플러그인, `mavenBom` 으로 `egovframe-rte-root` | `6.2.19-egov.2` |

## 검사

`ci.sh` 는 라이브러리와 BOM을 설치하고 위 명령을 모두 실행한 뒤, 선택된 버전과 출력, 일부러 실패시키는 예의 오류 문구를 확인한다.

```bash
bash ci.sh
```
