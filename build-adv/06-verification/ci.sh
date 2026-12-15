#!/bin/bash
# 6편 의존성 검증과 SBOM 실습을 검사한다.
#   - lib 의 tax-util 을 임시 폴더의 파일 저장소(repo)에 배포하고, 그 저장소 안의 JAR 를 일부러 바꾼다
#   - Maven: 기본 정책(warn), -C, checksumPolicy fail, JAR 와 체크섬 파일 동시 변조, 신뢰 체크섬, failIfMissing
#   - Gradle: 검증 파일 만들기, 변조 차단, 새 의존성과 플러그인 추가
#   - SBOM: Maven 과 Gradle 의 CycloneDX 플러그인
# 변조는 임시 폴더에 복사한 사본의 저장소 안에서만 한다. 소스 폴더와 ~/.m2 는 바꾸지 않는다.
set -euo pipefail
cd "$(dirname "$0")"

WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
cp -R lib app gapp "$WORK"/
REPO="file://$WORK/repo"                           # 글의 ~/build-adv/06/repo 에 해당하는 파일 저장소
D="$WORK/repo/com/example/verify/tax-util/1.0.0"   # 변조할 파일이 있는 폴더
G="--no-daemon -q"

sha1() { if command -v sha1sum >/dev/null; then sha1sum "$1" | cut -d' ' -f1; else shasum "$1" | cut -d' ' -f1; fi; }
md5() { if command -v md5sum >/dev/null; then md5sum "$1" | cut -d' ' -f1; else md5 -q "$1"; fi; }
# 저장소의 tax-util JAR 를 주어진 파일로 바꾸고, 체크섬 파일도 그 JAR 에 맞춰 다시 만든다(동시 변조).
put_jar() {
  cp "$1" "$D/tax-util-1.0.0.jar"
  sha1 "$D/tax-util-1.0.0.jar" | tr -d '\n' > "$D/tax-util-1.0.0.jar.sha1"
  md5 "$D/tax-util-1.0.0.jar" | tr -d '\n' > "$D/tax-util-1.0.0.jar.md5"
}
# 조건이 거짓이면 검사를 멈춘다.
must() { local desc=$1; shift; "$@" || { echo "실패: $desc"; exit 1; }; echo "확인: $desc"; }
has() { grep -F -- "$1" >/dev/null || { echo "실패: 기대 문구 없음: $1"; exit 1; }; echo "확인: $1"; }
expect_fail() {
  local pattern=$1; shift
  local out
  if out=$("$@" 2>&1); then echo "실패: 실패해야 하는데 성공했다: $*"; echo "$out" | tail -20; exit 1; fi
  echo "$out" | grep -F -- "$pattern" >/dev/null || { echo "실패: 기대 문구 없음: $pattern"; echo "$out" | tail -30; exit 1; }
  echo "확인(실패가 정상): $pattern"
}
expect_ok() {
  local pattern=$1; shift
  local out
  out=$("$@" 2>&1) || { echo "실패: $*"; echo "$out" | tail -30; exit 1; }
  echo "$out" | grep -F -- "$pattern" >/dev/null || { echo "실패: 기대 문구 없음: $pattern"; echo "$out" | tail -30; exit 1; }
  echo "확인: $pattern"
}
# 앱을 컴파일하고 의존성 클래스패스로 실행한 결과를 출력한다.
run_app() {
  ./mvnw -B -q "$@" compile dependency:build-classpath -Dmdep.outputFile=cp.txt
  java -cp "target/classes:$(cat cp.txt)" com.example.app.Main
}

echo "== 1. 실습 준비: tax-util 배포와 앱 실행"
cd "$WORK/lib"
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-lib" deploy -DaltDeploymentRepository=filerepo::"$REPO"
must "저장소 파일 9개" [ "$(find "$WORK/repo" -type f | wc -l | tr -d ' ')" = 9 ]
cp "$D/tax-util-1.0.0.jar" "$WORK/tax-util-good.jar"
cd "$WORK/app"
run_app -Dmaven.repo.local="$WORK/m2" | has '&lt;tax&gt; 1540'

echo "== 2. 기본 정책(warn)과 fail 정책"
printf 'x' >> "$D/tax-util-1.0.0.jar"
# 기본 정책은 경고만 출력하고 깨진 JAR 를 받아, 컴파일 단계에서 실패한다.
out=$(./mvnw -B -Dmaven.repo.local="$WORK/m2-warn" compile 2>&1) && { echo "실패: 깨진 JAR 로 컴파일이 성공했다"; exit 1; }
# 문구가 다르면 원인을 볼 수 있게 체크섬 관련 출력을 먼저 보여 준다.
if ! echo "$out" | grep -F '[WARNING] Checksum validation failed' | grep -qF '(REMOTE_EXTERNAL)'; then
  echo "$out" | grep -i -E 'checksum|integrity|WARNING|ERROR' | head -30
fi
echo "$out" | grep -F '[WARNING] Checksum validation failed' | has '(REMOTE_EXTERNAL)'
echo "$out" | has '[WARNING] Could not validate integrity of download from'
expect_fail "Checksum validation failed, expected '$(cat "$D/tax-util-1.0.0.jar.sha1")' (REMOTE_EXTERNAL)" \
  ./mvnw -B -C -Dmaven.repo.local="$WORK/m2-strict" compile
# POM 의 저장소 설정에 checksumPolicy fail 을 적어도 -C 와 같은 오류로 실패한다.
cp pom.xml pom.xml.orig
perl -0pi -e 's#(<id>lib-repo</id>)#$1\n      <releases>\n        <checksumPolicy>fail</checksumPolicy>\n      </releases>#' pom.xml
expect_fail "Could not transfer artifact com.example.verify:tax-util:jar:1.0.0 from/to lib-repo" \
  ./mvnw -B -Dmaven.repo.local="$WORK/m2-policy" compile
cp pom.xml.orig pom.xml

echo "== 3. JAR 와 체크섬 파일의 동시 변조"
cd "$WORK/lib"
perl -pi -e 's#interest \* 154 / 1000#interest * 100 / 1000#' src/main/java/com/example/verify/TaxUtil.java
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-lib" clean package
cp target/tax-util-1.0.0.jar "$WORK/tax-util-bad.jar"
put_jar "$WORK/tax-util-bad.jar"
cd "$WORK/app"
# -C 를 붙여도 체크섬 파일까지 바뀌었으므로 빌드가 성공하고 세금이 1,000원으로 바뀐다.
run_app -C -Dmaven.repo.local="$WORK/m2-swap" | has '&lt;tax&gt; 1000'

echo "== 4. 신뢰 체크섬"
put_jar "$WORK/tax-util-good.jar"
# .mvn/maven.config 에 신뢰 체크섬 설정이 있고, 기록할 때만 record=true 를 붙인다.
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-record" compile \
  -Daether.artifactResolver.postProcessor.trustedChecksums.record=true
must ".mvn/checksums/checksums.sha1" [ -f .mvn/checksums/checksums.sha1 ]
has "$(sha1 "$WORK/tax-util-good.jar")  com/example/verify/tax-util/1.0.0/tax-util-1.0.0.jar" < .mvn/checksums/checksums.sha1
has 'org/apache/maven/plugins/maven-compiler-plugin/' < .mvn/checksums/checksums.sha1
put_jar "$WORK/tax-util-bad.jar"
expect_fail "(PROVIDED) but is actually '$(sha1 "$WORK/tax-util-bad.jar")' (Trusted Checksums Source: summaryFile)" \
  ./mvnw -B -Dmaven.repo.local="$WORK/m2-trusted" compile
put_jar "$WORK/tax-util-good.jar"

echo "== 5. 기록에 없는 의존성(failIfMissing)"
perl -0pi -e 's#(\n  </dependencies>)#\n    <dependency>\n      <groupId>commons-codec</groupId>\n      <artifactId>commons-codec</artifactId>\n      <version>1.17.1</version>\n    </dependency>$1#' pom.xml
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-missing1" compile
echo "확인: 기본값(failIfMissing=false)은 성공"
expect_fail "Missing from summaryFile trusted checksum(s) [SHA-1] for artifact commons-codec:commons-codec:pom:1.17.1" \
  ./mvnw -B -Dmaven.repo.local="$WORK/m2-missing2" compile \
  -Daether.artifactResolver.postProcessor.trustedChecksums.failIfMissing=true
cp pom.xml.orig pom.xml

echo "== 6. Maven SBOM"
# 새로 추가된 CycloneDX 플러그인의 체크섬을 먼저 기록하고 install 까지 실행한다.
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-sbom" install -Daether.artifactResolver.postProcessor.trustedChecksums.record=true
./mvnw -B -Dmaven.repo.local="$WORK/m2-sbom" install | has 'interest-app-1.0.0-cyclonedx.json'
I="$WORK/m2-sbom/com/example/verify/interest-app/1.0.0"
must "로컬 저장소의 interest-app-1.0.0-cyclonedx.json" [ -f "$I/interest-app-1.0.0-cyclonedx.json" ]
must "로컬 저장소의 interest-app-1.0.0-cyclonedx.xml" [ -f "$I/interest-app-1.0.0-cyclonedx.xml" ]
has '"bom-ref" : "pkg:maven/org.apache.commons/commons-text@1.15.0?type=jar"' < target/bom.json
has '"bom-ref" : "pkg:maven/com.example.verify/tax-util@1.0.0?type=jar"' < target/bom.json
has '"bom-ref" : "pkg:maven/org.apache.commons/commons-lang3@' < target/bom.json
# Maven 플러그인이 만든 SBOM 은 다시 빌드해도 같은 파일이다.
cp target/bom.json "$WORK/bom1.json"
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-sbom" clean package
must "Maven SBOM 을 두 번 만들어도 같은 파일" cmp -s "$WORK/bom1.json" target/bom.json

echo "== 7. Gradle 의존성 검증"
cd "$WORK/gapp"
# 글의 순서대로 CycloneDX 플러그인이 없는 상태에서 검증 파일을 먼저 만든다.
cp build.gradle build.gradle.orig
perl -ni -e "print unless /id 'org.cyclonedx.bom'/" build.gradle
./gradlew $G --write-verification-metadata sha256 help >/dev/null
has '<component group="com.example.verify" name="tax-util" version="1.0.0">' < gradle/verification-metadata.xml
has '<verify-metadata>true</verify-metadata>' < gradle/verification-metadata.xml
expect_ok '&lt;tax&gt; 1540' ./gradlew $G run
put_jar "$WORK/tax-util-bad.jar"
expect_fail "One artifact failed verification: tax-util-1.0.0.jar (com.example.verify:tax-util:1.0.0) from repository libRepo" \
  ./gradlew $G run
put_jar "$WORK/tax-util-good.jar"
# 검증 파일에 없는 의존성 추가
cp build.gradle build.gradle.noplugin
perl -pi -e "s#(implementation 'org.apache.commons:commons-text:1.15.0')#\$1\n    implementation 'commons-codec:commons-codec:1.17.1'#" build.gradle
expect_fail "commons-codec-1.17.1.jar (commons-codec:commons-codec:1.17.1) from repository MavenRepo" ./gradlew $G compileJava
cp build.gradle.noplugin build.gradle
# 검증 파일에 없는 플러그인 추가
cp build.gradle.orig build.gradle
expect_fail "org.cyclonedx.bom.gradle.plugin-3.6.1.pom (org.cyclonedx.bom:org.cyclonedx.bom.gradle.plugin:3.6.1) from repository Gradle Central Plugin Repository" \
  ./gradlew $G help

echo "== 8. Gradle SBOM"
./gradlew $G --write-verification-metadata sha256 cyclonedxBom
B=build/reports/cyclonedx/bom.json
must "build/reports/cyclonedx-direct/bom.json" [ -f build/reports/cyclonedx-direct/bom.json ]
must "$B" [ -f "$B" ]
has 'pkg:maven/org.apache.commons/commons-text@1.15.0' < "$B"
has 'pkg:maven/com.example.verify/tax-util@1.0.0' < "$B"
has 'pkg:maven/com.example.verify/interest-app@1.0.0' < "$B"
expect_ok '&lt;tax&gt; 1540' ./gradlew $G run

echo "6편 검사 통과"
