# Spring Boot 실습 고급

Spring Boot 4.2.0과 Java 25로 만든 실습 코드입니다. 편마다 독립 프로젝트를 두고, 루트에서 한 번에 빌드하고 테스트할 수 있게 묶었습니다.

## 준비물

- JDK 25. 11편 변환 전 프로젝트와 `versions/` 폴더는 JDK 17로 실행합니다.
- Docker. 테스트가 Testcontainers로 PostgreSQL과 Jaeger 컨테이너를 띄웁니다. Docker 소켓이 `/var/run/docker.sock` 이 아니면 `DOCKER_HOST` 를 지정합니다.
- 6편의 네이티브 실행 파일은 GraalVM 25, 1편과 7편의 이미지 실행은 kind와 kubectl이 있어야 합니다. 이 둘은 테스트에 들어 있지 않습니다.

## 빌드와 테스트

루트 폴더에서 아래 명령을 실행합니다. 두 도구는 같은 테스트를 실행합니다.

| 구분 | Gradle | Maven |
| --- | --- | --- |
| 전체 빌드와 테스트 | `./gradlew build` | `./mvnw verify` |
| 테스트만 실행 | `./gradlew test` | `./mvnw test` |
| 한 편만 테스트 | `./gradlew :ch04-pool:test` | `./mvnw -pl ch04-pool test` |
| 8편만 테스트 | `cd ch08-structure && ../gradlew build` | `./mvnw -pl ch08-structure -amd verify` |
| 실행할 jar 만들기 | 편 폴더에서 `../gradlew bootJar` | 편 폴더에서 `../mvnw -DskipTests package` |
| 결과물 지우기 | `./gradlew clean` | `./mvnw clean` |

글의 `./gradlew`, `./mvnw` 명령은 편 폴더에서 `../gradlew`, `../mvnw` 로 바꿔 실행합니다. 11편 변환 후 프로젝트는 `../../gradlew` 입니다.

## 편 폴더

| 폴더 | 편 | 내용 | jar 이름 |
| --- | --- | --- | --- |
| `ch01-actuator` | 1편 | health 그룹, 가용성 상태, 정상 종료, 쿠버네티스 매니페스트 | `demo-0.0.1-SNAPSHOT.jar` |
| `ch02-observability` | 2편 | Prometheus 지표, OpenTelemetry 추적, 샘플링 | `demo-0.0.1-SNAPSHOT.jar` |
| `ch03-virtual-thread` | 3편 | 가상 스레드, 고정(pinning) | `demo-0.0.1-SNAPSHOT.jar` |
| `ch04-pool` | 4편 | HikariCP와 Tomcat 스레드 지표, 연결 대기 시간 초과, 누수 감지 | `demo-0.0.1-SNAPSHOT.jar` |
| `ch05-startup` | 5편 | Spring AOT, 조건부 빈, AOT 캐시 측정 스크립트 | `demo-0.0.1-SNAPSHOT.jar` |
| `ch06-native` | 6편 | 네이티브 이미지 설정, 런타임 힌트 | `demo-0.0.1-SNAPSHOT.jar` |
| `ch07-container` | 7편 | Dockerfile 세 가지, Buildpacks 설정 | `demo-0.0.1-SNAPSHOT.jar` |
| `ch08-structure` | 8편 | core, infra, app 멀티 모듈, ArchUnit | `app/build/libs/app-0.0.1-SNAPSHOT.jar` |
| `ch09-modulith` | 9편 | Spring Modulith 모듈 검증, 이벤트 발행 기록 | `shop-0.0.1-SNAPSHOT.jar` |
| `ch10-ops-security` | 10편 | 관리 포트 분리, Actuator 접근 제한, 설정 트리 | `ops-0.0.1-SNAPSHOT.jar` |
| `ch11-upgrade/after-4.2` | 11편 | OpenRewrite로 4.2까지 올린 결과 | `legacy-0.0.1-SNAPSHOT.jar` |

## 실습 준비 명령

테스트는 컨테이너를 직접 띄우므로 아래 명령이 필요하지 않습니다. 글처럼 앱을 직접 실행할 때만 씁니다.

| 편 | 명령 |
| --- | --- |
| 1편 | `docker run -d --name act-pg -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=actuator -p 5433:5432 postgres:18-alpine` |
| 2편 | `docker run -d --name obs-jaeger -p 16686:16686 -p 4317:4317 -p 4318:4318 jaegertracing/jaeger:2.23.0` |
| 4~6편 | `docker run -d --name pool-pg -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=shop -p 5434:5432 postgres:18` |
| 8편 | `docker run -d --name shop-pg -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=shop -p 5435:5432 postgres:18` |
| 9편 | `docker run -d --name modulith-pg -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=shop -p 5436:5432 postgres:18` |

8편은 `orders` 테이블, 9편은 `orders` 와 `stock` 테이블이 있어야 합니다. 테이블을 만드는 SQL은 `ch08-structure/app/src/test/resources/orders.sql` 과 `ch09-modulith/src/test/resources/shop.sql` 에 있습니다.

```bash
docker exec -i shop-pg psql -U app -d shop < ch08-structure/app/src/test/resources/orders.sql
docker exec -i modulith-pg psql -U app -d shop < ch09-modulith/src/test/resources/shop.sql
```

## 이미지, 클러스터, 네이티브 실행 파일

아래 명령은 테스트와 CI에서 실행하지 않습니다.

```bash
# 1편: 이미지를 만들어 kind 클러스터에 배포한다
cd ch01-actuator
../gradlew bootJar
docker build -t demo-actuator:1.0 .
kind create cluster --name spring-adv
kind load docker-image demo-actuator:1.0 --name spring-adv
kubectl apply -f postgres.yaml -f demo.yaml

# 6편: 네이티브 실행 파일을 만든다(GraalVM 25)
cd ch06-native
export JAVA_HOME=<GraalVM 25 경로>
../gradlew nativeCompile        # Maven: ../mvnw -Pnative native:compile
./build/native/nativeCompile/demo

# 7편: Dockerfile 과 Buildpacks 로 이미지를 만든다
cd ch07-container
../gradlew bootJar
docker build -f Dockerfile.simple -t demo:simple .
docker build -t demo:layered .
docker build -f Dockerfile.aot -t demo:aot .
../gradlew bootBuildImage       # Maven: ../mvnw spring-boot:build-image

# 7편: 네이티브 이미지는 6편 폴더에서 만든다
cd ch06-native
../gradlew bootBuildImage --imageName=demo:native
```

## 10편 비밀값 파일

`ch10-ops-security/secrets/` 에는 실습용 값이 든 `*.example` 파일만 있습니다. 설정 트리 실습을 하려면 `.example` 을 뗀 이름으로 복사합니다. 복사한 파일은 `.gitignore` 에 들어 있습니다.

```bash
cd ch10-ops-security
cp secrets/app/payment/api-key.example secrets/app/payment/api-key
cp secrets/spring/security/user/password.example secrets/spring/security/user/password
chmod 600 secrets/app/payment/api-key secrets/spring/security/user/password
../gradlew bootJar
java -jar build/libs/ops-0.0.1-SNAPSHOT.jar --spring.config.import=configtree:secrets/
```

## 루트 빌드 밖의 폴더

아래 폴더는 Spring Boot 2.7과 3.5를 비교하는 프로젝트라서 루트 빌드와 CI에 들어 있지 않습니다. 폴더마다 Wrapper가 있고, JDK 17로 실행합니다. 2.7 Gradle 프로젝트는 Gradle 9에서 빌드되지 않으므로 Wrapper가 Gradle 8.14.3입니다.

```bash
export JAVA_HOME=<JDK 17 경로>
```

| 폴더 | 편 | 도구 | 명령 |
| --- | --- | --- | --- |
| `ch11-upgrade/before-2.7` | 11편 | Gradle 8.14.3, Maven | `./gradlew test`, `./mvnw test` |
| `versions/observability-3.5` | 2편 | Maven | `./mvnw -q -DskipTests package` |
| `versions/observability-2.7` | 2편 | Maven | `./mvnw -q -DskipTests package` |
| `versions/demo-3.5` | 3, 5, 6, 7편 | Maven | `./mvnw -q -DskipTests package` |
| `versions/demo-2.7` | 3, 5, 7편 | Maven | `./mvnw -q -DskipTests package` |
| `versions/structure-3.5` | 8편 | Gradle 9.9.4 | `./gradlew build` |
| `versions/structure-2.7` | 8편 | Gradle 8.14.3 | `./gradlew build` |
| `versions/modulith-3.5` | 9편 | Gradle 9.9.4 | `./gradlew test --tests '*ModularityTests'` |
| `versions/ops-3.5` | 10편 | Gradle 9.9.4 | `./gradlew bootJar` |
| `versions/ops-2.7` | 10편 | Gradle 8.14.3 | `./gradlew bootJar` |

11편의 변환은 `before-2.7` 폴더를 복사한 뒤 복사본에서 실행합니다. 변환 명령이 폴더의 파일을 직접 고치기 때문입니다.

```bash
cp -R ch11-upgrade/before-2.7 /tmp/legacy && cd /tmp/legacy
./gradlew rewriteDryRun        # 바뀔 내용만 미리 본다
./gradlew rewriteRun           # 파일을 고친다
./mvnw -B org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:6.37.1 \
  -Drewrite.activeRecipes=org.openrewrite.java.spring.boot4.UpgradeSpringBoot_4_0
```

`versions/modulith-3.5` 의 `InventoryModuleTests` 와 앱 실행에는 9편의 `modulith-pg` 컨테이너와 `shop35` 데이터베이스가 있어야 합니다.
