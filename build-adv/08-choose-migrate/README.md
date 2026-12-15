# 빌드 도구 실습 심화 8편: 도구 선택 기준과 전환

Maven 프로젝트(`shop/`)를 `gradle init` 으로 Gradle 빌드로 변환하고, 변환되지 않은 설정을 고친 결과(`shop-gradle/`)와 결과물을 비교하는 예제다. Gradle이 만든 POM으로 반대 방향의 전환에서 그대로 쓰면 안 되는 곳도 확인한다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다(Maven 3.10.2, Gradle 9.9.3).
- 인터넷 연결. Maven Central에서 의존성과 플러그인을 받는다.
- `unzip`, `xxd`, `diff`. 결과물 비교 스크립트(`compare.sh`)가 쓴다.

## 폴더

| 순번 | 파일 | 내용 |
| --- | --- | --- |
| 1 | `shop/` | 기준이 되는 Maven 프로젝트. `shop-core`(JAR)와 `shop-web`(WAR) 모듈이 있다 |
| 2 | `shop-gradle/` | `shop/` 을 `gradle init` 으로 변환한 뒤 고친 Gradle 프로젝트. `gradle init` 은 `pom.xml` 을 지우지 않으므로 Maven으로도 빌드할 수 있다 |
| 3 | `compare.sh` | 두 빌드의 JAR, WAR를 비교하는 스크립트 |
| 4 | `ci.sh` | 변환부터 비교까지 확인하는 검사 스크립트 |

`shop-gradle/` 에서 고친 파일은 `buildSrc/src/main/groovy/buildlogic.java-conventions.gradle` 과 `shop-core/build.gradle` 둘이다. 나머지 Gradle 파일은 `gradle init` 이 만든 그대로이고, 한글 주석만 더했다.

## Maven 빌드

`shop/` 에서 기준이 될 결과물을 만든다.

```bash
cd shop
./mvnw -B -q clean install
ls shop-core/target/*.jar shop-web/target/*.war
```

`shop-core/target/shop-core-1.0.0.jar` 와 `shop-web/target/shop-web-1.0.0.war` 가 생긴다.

## gradle init 으로 변환

`shop-gradle/` 은 아래 명령으로 만들었다. 직접 다시 해 보려면 이 폴더에서 `shop/` 을 새 폴더로 복사한 뒤 변환한다. 설치한 `gradle` 이 없으면 `shop-gradle/gradlew -p <폴더>` 로 실행해도 된다.

```bash
rsync -a --exclude target shop/ /tmp/shop-converted/
cd /tmp/shop-converted
gradle init --type pom --dsl groovy --overwrite
gradle --console=plain build
```

변환한 빌드는 저장소 목록 맨 앞에 `mavenLocal()` 을 두므로, 실패하는 단계가 Maven 로컬 저장소(`~/.m2`)의 내용에 따라 다르다. 로컬 저장소가 비어 있으면 `sourceCompatibility` 1.8 과 JUnit 6(Java 17 이상)이 맞지 않아 `is only compatible with JVM runtime version 17 or newer` 를 출력하고 의존성 해석에서 실패한다. Maven 으로 한 번 빌드해 JUnit 이 로컬 저장소에 있으면 `Execution failed for task ':shop-core:test'.` 와 `There are test sources present and no filters are applied, but the test task did not discover any tests to execute.` 를 출력하고 실패한다. JUnit 실행 설정이 옮겨지지 않았기 때문이므로 실패하는 것이 정상이다. 컴파일할 때는 `source value 8 is obsolete` 경고도 나온다.

## 고친 Gradle 빌드와 결과물 비교

`shop-gradle/` 에서 빌드하고 JAR 안의 `app.properties` 를 확인한다.

```bash
cd shop-gradle
./gradlew --console=plain clean build
unzip -p shop-core/build/libs/shop-core-1.0.0.jar app.properties
```

`app.version=1.0.0` 과 `app.env=local` 이 나온다. 두 프로젝트를 모두 빌드한 뒤, 이 폴더에서 결과물을 비교한다.

```bash
bash compare.sh shop shop-gradle
```

파일 목록은 Maven이 넣는 `META-INF/maven` 아래 항목(WAR 2개, JAR 5개)만 다르다. 클래스 파일 머리는 두 빌드 모두 `cafebabe00000041`(Java 21)이다. 매니페스트는 Maven 쪽에만 `Created-By`, `Java-Version`, `Build-Jdk-Spec` 이 있고, 파일 시각은 Maven이 `12-01-2026 00:00`, Gradle이 `02-01-1980 00:00` 이다. 스크립트는 `META-INF/maven` 밖의 파일 목록, `app.properties`, 테스트 수가 다르면 0이 아닌 값으로 끝난다.

나머지 비교 명령은 이렇다. 1번은 `shop/` 에서, 2번은 `shop-gradle/` 에서 실행한다.

| 순번 | 하는 일 | 명령 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | Maven 의존성 목록 | `./mvnw -B dependency:tree -pl shop-core` | `commons-text` 1.15.0, `commons-lang3` 3.20.0 |
| 2 | Gradle 의존성 목록 | `./gradlew -q :shop-core:dependencies --configuration runtimeClasspath` | 1번과 같은 두 라이브러리 |

## prod 값으로 빌드

Maven은 `-Pprod`, Gradle은 `-Papp.env=prod` 로 `app.properties` 에 `app.env=prod` 를 넣는다. `PriceFormatterTest` 의 `env` 테스트는 `local/1.0.0` 을 기대하므로, 테스트를 건너뛰고 빌드한다.

이 폴더에서 실행한다.

```bash
(cd shop && ./mvnw -B -q clean package -Pprod -DskipTests)
(cd shop-gradle && ./gradlew -q clean build -Papp.env=prod -x test)
```

테스트를 건너뛰지 않으면 `expected: <local/1.0.0> but was: <prod/1.0.0>` 로 테스트가 실패한다. 테스트가 기본값을 기대하기 때문이므로 실패하는 것이 정상이다. 확인한 뒤에는 기본값으로 다시 빌드한다.

## Gradle에서 Maven으로 전환

`shop-gradle/` 에서 `maven-publish` 플러그인이 만드는 POM을 확인한다.

```bash
cd shop-gradle
./gradlew -q generatePomFileForMavenPublication
cat shop-web/build/publications/maven/pom-default.xml
```

생성된 POM에는 `war` 패키징과 빌드 설정이 없고, 서블릿 API(`providedCompile`)가 `runtime` 범위로 들어 있다. 이 범위를 그대로 쓰면 Maven 컴파일이 실패한다. `shop/` 을 새 폴더로 복사해 확인한다.

```bash
rsync -a --exclude target shop/ /tmp/shop-runtime/
cd /tmp/shop-runtime
sed -i.bak 's#<scope>provided</scope>#<scope>runtime</scope>#' shop-web/pom.xml
./mvnw -B clean package -DskipTests
```

`PriceServlet.java:[4,34] package jakarta.servlet.annotation does not exist` 로 컴파일이 실패한다. `runtime` 범위 의존성은 컴파일 클래스패스에 들어가지 않으므로 실패하는 것이 정상이다.

## 검사

`ci.sh` 는 임시 폴더에서 `gradle init` 변환을 다시 해 만든 파일과 내용이 글과 `shop-gradle/` 과 맞는지 확인한다. 이어서 고치지 않은 빌드의 실패, 고친 빌드의 결과물 비교, 의존성 목록, 생성된 POM, `runtime` 범위의 컴파일 실패를 차례로 확인한다. Maven 로컬 저장소는 임시 폴더에 두고 끝나면 지운다.

```bash
bash ci.sh
```
