# 의존성 검증과 SBOM

사내 저장소 대신 파일 저장소(`repo`)에 라이브러리를 배포하고, 저장소 안의 JAR를 일부러 바꿔 Maven과 Gradle이 바뀐 파일을 막는지 확인하는 예제다. Maven의 신뢰 체크섬(trusted checksums)과 Gradle의 의존성 검증(dependency verification)으로 체크섬을 프로젝트에 기록하고, CycloneDX 플러그인으로 SBOM을 만든다.

## 준비물

- JDK 25. 빌드 도구는 프로젝트마다 들어 있는 Wrapper(`./mvnw` 는 Maven 3.10.2, `./gradlew` 는 Gradle 9.9.3)가 내려받는다.
- 인터넷 연결. Commons Text와 플러그인을 Maven Central과 Gradle 플러그인 포털에서 받는다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `lib` | 이자의 15.4%를 세금으로 돌려주는 라이브러리 `tax-util`(Maven) |
| 2 | `app` | `tax-util` 과 Commons Text를 쓰는 Maven 앱. `.mvn/maven.config` 에 신뢰 체크섬 설정이 들어 있다 |
| 3 | `gapp` | `app` 과 같은 소스의 Gradle 앱. CycloneDX 플러그인이 들어 있다 |
| 4 | `repo` | `lib` 을 배포하면 생기는 파일 저장소. 이 폴더 안의 파일만 바꿔 변조를 흉내 낸다 |

`app` 과 `gapp` 은 이 폴더의 `repo` 를 저장소로 쓴다. 명령은 모두 이 폴더에서 시작한다. `repo`, `tax-util-good.jar`, `app/.mvn/checksums`, `gapp/gradle/verification-metadata.xml` 은 실습하면서 생기는 파일이다. 실습을 처음부터 다시 하려면 이 파일들을 지운다.

## 실습 준비

`tax-util` 을 배포하고, 나중에 되돌릴 수 있게 정상 JAR를 복사해 둔다. 앱을 실행하면 `&lt;tax&gt; 1540` 이 출력된다.

```bash
(cd lib && ./mvnw -B -q deploy -DaltDeploymentRepository=filerepo::file://$PWD/../repo)
find repo -type f | sort
cp repo/com/example/verify/tax-util/1.0.0/tax-util-1.0.0.jar tax-util-good.jar
cd app
./mvnw -B -q compile dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp "target/classes:$(cat cp.txt)" com.example.app.Main
cd ..
```

저장소의 JAR와 체크섬 파일을 바꾸는 명령은 아래와 같다. `D` 는 `tax-util` 1.0.0 파일이 있는 폴더다. Linux에서는 `md5 -q` 대신 `md5sum` 을 쓴다.

```bash
D=repo/com/example/verify/tax-util/1.0.0
# JAR 끝에 1바이트를 덧붙여 체크섬 파일과 맞지 않게 만든다.
printf 'x' >> $D/tax-util-1.0.0.jar
# 세율을 10%로 바꾼 JAR 로 교체하고 체크섬 파일도 새 JAR 에 맞춘다(동시 변조).
sed -i '' 's#interest \* 154 / 1000#interest * 100 / 1000#' lib/src/main/java/com/example/verify/TaxUtil.java
(cd lib && ./mvnw -B -q clean package)
cp lib/target/tax-util-1.0.0.jar $D/
shasum $D/tax-util-1.0.0.jar | cut -d' ' -f1 | tr -d '\n' > $D/tax-util-1.0.0.jar.sha1
md5 -q $D/tax-util-1.0.0.jar | tr -d '\n' > $D/tax-util-1.0.0.jar.md5
# 정상 파일로 되돌린다.
cp tax-util-good.jar $D/tax-util-1.0.0.jar
shasum $D/tax-util-1.0.0.jar | cut -d' ' -f1 | tr -d '\n' > $D/tax-util-1.0.0.jar.sha1
md5 -q $D/tax-util-1.0.0.jar | tr -d '\n' > $D/tax-util-1.0.0.jar.md5
```

세율을 바꾼 뒤에는 `TaxUtil.java` 의 `100` 을 `154` 로 되돌린다.

## Maven의 체크섬 확인

`app` 폴더에서 실행한다. 다른 프로젝트의 로컬 저장소를 건드리지 않도록 `-Dmaven.repo.local` 로 새 로컬 저장소를 지정한다.

| 순번 | 저장소 상태 | 명령 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | JAR 끝에 1바이트 덧붙임 | `./mvnw -B -Dmaven.repo.local=../build/m2-warn compile` | `[WARNING] Checksum validation failed, … (REMOTE_EXTERNAL)` 뒤 컴파일 오류로 실패 |
| 2 | 1번과 같음 | `./mvnw -B -C -Dmaven.repo.local=../build/m2-strict compile` | `Could not transfer artifact … Checksum validation failed` 로 실패 |
| 3 | JAR와 체크섬 파일 동시 변조 | `./mvnw -B -C -Dmaven.repo.local=../build/m2-swap compile dependency:build-classpath -Dmdep.outputFile=cp.txt` | 성공. 실행하면 `&lt;tax&gt; 1000` |

1번과 2번은 실패하는 것이 정상이다. `pom.xml` 의 주석에 있는 `<checksumPolicy>fail</checksumPolicy>` 를 저장소 설정에 넣어도 2번과 같은 오류로 실패한다.

## 신뢰 체크섬

`app/.mvn/maven.config` 에 신뢰 체크섬을 켜는 네 줄이 들어 있다. 기록한 체크섬이 없으면 비교하지 않으므로, 위의 실습은 이 설정이 있어도 결과가 같다. 저장소를 정상 파일로 되돌린 뒤 체크섬을 기록한다.

```bash
cd app
./mvnw -B -Dmaven.repo.local=../build/m2-record compile \
  -Daether.artifactResolver.postProcessor.trustedChecksums.record=true
grep tax-util .mvn/checksums/checksums.sha1
```

기록한 뒤 저장소의 JAR와 체크섬 파일을 다시 동시에 바꾸고 빌드하면 실패한다. 실패하는 것이 정상이다.

```bash
./mvnw -B -Dmaven.repo.local=../build/m2-trusted compile
```

```text
[ERROR] 	Checksum validation failed, expected '…' (PROVIDED) but is actually '…' (Trusted Checksums Source: summaryFile)
```

`pom.xml` 에 `commons-codec:commons-codec:1.17.1` 을 추가하고 기록 없이 빌드하면 성공한다. `-Daether.artifactResolver.postProcessor.trustedChecksums.failIfMissing=true` 를 붙이면 `Missing from summaryFile trusted checksum(s) [SHA-1] for artifact commons-codec:commons-codec:pom:1.17.1` 오류로 실패한다. 이것도 실패하는 것이 정상이다.

## Gradle의 의존성 검증

저장소를 정상 파일로 되돌린 뒤 `gapp` 폴더에서 검증 파일을 만들고 실행한다. `&lt;tax&gt; 1540` 이 출력된다.

```bash
cd gapp
./gradlew --write-verification-metadata sha256 help
./gradlew run -q
```

`build.gradle` 에는 CycloneDX 플러그인이 들어 있으므로, 검증 파일에 플러그인 항목도 함께 기록된다. 일부러 실패시키는 경우는 아래와 같다. 모두 실패하는 것이 정상이다.

| 순번 | 하는 일 | 기대 오류 |
| --- | --- | --- |
| 1 | 저장소의 JAR와 체크섬 파일을 동시에 바꾸고 `./gradlew run` | `One artifact failed verification: tax-util-1.0.0.jar (com.example.verify:tax-util:1.0.0) from repository libRepo` |
| 2 | `dependencies` 에 `implementation 'commons-codec:commons-codec:1.17.1'` 을 추가하고 `./gradlew compileJava` | `commons-codec-1.17.1.jar (commons-codec:commons-codec:1.17.1) from repository MavenRepo` |
| 3 | 플러그인을 뺀 상태에서 검증 파일을 만든 뒤 플러그인을 다시 넣고 `./gradlew help` | `org.cyclonedx.bom.gradle.plugin-3.6.1.pom … from repository Gradle Central Plugin Repository` |

서명까지 기록하려면 `./gradlew --write-verification-metadata pgp,sha256 --export-keys help` 를 실행한다. 키 서버에서 공개 키를 받으므로 키 서버에 접속할 수 있어야 하고, `ci.sh` 에는 넣지 않았다.

## SBOM

Maven은 `package` 단계에서 `target/bom.json` 과 `target/bom.xml` 을 만들고, `install` 하면 `interest-app-1.0.0-cyclonedx.json` 과 `-cyclonedx.xml` 이 로컬 저장소에 함께 설치된다. 신뢰 체크섬 기록이 있으면 새 플러그인의 체크섬도 먼저 기록한다.

```bash
cd app
./mvnw -B -Daether.artifactResolver.postProcessor.trustedChecksums.record=true install
cd ../gapp
./gradlew --write-verification-metadata sha256 cyclonedxBom
cat build/reports/cyclonedx/bom.json
```

두 SBOM의 구성요소는 `tax-util`, `commons-text`, `commons-lang3` 의 세 개다. Maven이 만든 `bom.json` 은 다시 만들어도 같은 파일이고, Gradle이 만든 파일은 만들 때마다 `serialNumber` 와 `metadata.timestamp` 가 달라진다.

## 한 번에 검사

`ci.sh` 는 위의 명령을 임시 폴더의 사본에서 모두 실행하고, 출력 문구가 기대와 같은지 확인한다. 변조는 사본의 `repo` 안에서만 하고, 이 폴더와 `~/.m2` 는 바꾸지 않는다.

```bash
bash ci.sh
```

이 폴더에는 서명 키나 비밀번호가 들어가는 파일이 없다.
