#!/bin/bash
# 2편 래퍼 실습을 GitHub Actions(JDK 25)에서 다시 확인한다.
# 체크섬 확인은 배포 파일을 새로 내려받을 때만 일어나므로, 체크섬 시험은
# MAVEN_USER_HOME, GRADLE_USER_HOME 을 빈 임시 폴더로 바꿔 실행한다.
set -euo pipefail
cd "$(dirname "$0")"

# 실패해야 하는 명령을 실행하고, 실패했는지와 출력에 기대한 문구가 있는지 확인한다.
#   expect_fail <설명> <찾을 문구> <명령...>
expect_fail() {
  local desc="$1" pattern="$2"; shift 2
  local out
  if out=$("$@" 2>&1); then
    echo "실패해야 하는데 성공했다: $desc"; echo "$out" | tail -20; exit 1
  fi
  if ! grep -qF -- "$pattern" <<<"$out"; then
    echo "오류 문구가 다르다: $desc (기대: $pattern)"; echo "$out" | tail -20; exit 1
  fi
  echo "[ok] 실패 확인: $desc"
}

# 클래스 파일의 major 버전을 확인한다. Java 25 는 69 다.
expect_major() {
  local major
  major=$(javap -v "$1" | awk '/major version/ {print $3}')
  [ "$major" = "$2" ] || { echo "클래스 파일 버전이 $major 다(기대 $2): $1"; exit 1; }
  echo "[ok] 클래스 파일 버전 $major: $1"
}

# 프로젝트 폴더를 임시 폴더로 복사한다. 빌드 결과물은 빼고 복사한다.
copy_project() {
  cp -R "$1" "$2"
  rm -rf "$2/build" "$2/target" "$2/.gradle"
}

# SHA 값 계산. Linux 는 sha256sum, macOS 는 shasum 을 쓴다.
sha() { if command -v "sha${1}sum" >/dev/null; then "sha${1}sum" "$2"; else shasum -a "$1" "$2"; fi | cut -d' ' -f1; }

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
GRADLE_SUM=4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b   # gradle-9.9.3-bin.zip
GRADLE_8_SUM=$(curl -fsSL https://services.gradle.org/distributions/gradle-8.14.8-bin.zip.sha256)

# 1. 래퍼 파일과 실행 권한
for f in maven-hello/mvnw maven-hello/mvnw.cmd maven-hello/.mvn/wrapper/maven-wrapper.properties \
         gradle-hello/gradlew gradle-hello/gradlew.bat gradle-hello/gradle/wrapper/gradle-wrapper.jar \
         gradle-hello/gradle/wrapper/gradle-wrapper.properties gradle-hello/gradle/gradle-daemon-jvm.properties; do
  [ -f "$f" ] || { echo "래퍼 파일이 없다: $f"; exit 1; }
done
[ -x maven-hello/mvnw ] && [ -x gradle-hello/gradlew ] || { echo "래퍼 스크립트에 실행 권한이 없다"; exit 1; }
echo "[ok] 래퍼 파일과 실행 권한"

# 2. 빈 MAVEN_USER_HOME 에서 Maven 래퍼로 빌드한다. 체크섬 확인을 거쳐 Maven 3.10.2 를 내려받는다.
out=$(cd maven-hello && MAVEN_USER_HOME="$TMP/m2" ./mvnw -B -v)
grep -q "Apache Maven 3.10.2" <<<"$out" || { echo "$out"; exit 1; }
grep -q "$TMP/m2/wrapper/dists/apache-maven-3.10.2/" <<<"$out" || { echo "Maven home 위치가 다르다"; echo "$out"; exit 1; }
(cd maven-hello && MAVEN_USER_HOME="$TMP/m2" ./mvnw -B -q package)
expect_major maven-hello/target/classes/demo/Hello.class 69

# 3. 공개된 SHA-512 로 Maven 배포 파일을 확인하고, 그 파일의 SHA-256 이 설정 파일의 값과 같은지 본다.
U=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.10.2/apache-maven-3.10.2-bin.zip
curl -fsSL -o "$TMP/maven.zip" "$U"
[ "$(curl -fsSL "$U.sha512" | cut -c1-128)" = "$(sha 512 "$TMP/maven.zip")" ] \
  || { echo "Maven 배포 파일의 SHA-512 가 공개된 값과 다르다"; exit 1; }
grep -q "^distributionSha256Sum=$(sha 256 "$TMP/maven.zip")$" maven-hello/.mvn/wrapper/maven-wrapper.properties \
  || { echo "maven-wrapper.properties 의 SHA-256 이 계산한 값과 다르다"; exit 1; }
echo "[ok] Maven 배포 파일의 SHA-512 와 SHA-256"
# Maven 팀은 .sha256 파일을 공개하지 않는다.
code=$(curl -s -o /dev/null -w '%{http_code}' "$U.sha256")
[ "$code" = "404" ] || echo "[참고] $U.sha256 응답 코드가 404 가 아니다: $code"

# 4. Maven 체크섬을 한 글자 바꾸면, 빈 MAVEN_USER_HOME 에서 래퍼가 멈춘다.
copy_project maven-hello "$TMP/m-bad"
sed -i.bak 's/^distributionSha256Sum=7/distributionSha256Sum=0/' "$TMP/m-bad/.mvn/wrapper/maven-wrapper.properties"
expect_fail "Maven 래퍼 체크섬 불일치" "Failed to validate Maven distribution SHA-256" \
  env MAVEN_USER_HOME="$TMP/m2-bad" "$TMP/m-bad/mvnw" -v
# 이미 내려받아 둔 배포 파일은 다시 확인하지 않으므로 같은 래퍼가 실행된다.
(cd "$TMP/m-bad" && MAVEN_USER_HOME="$TMP/m2" ./mvnw -v >/dev/null)
echo "[ok] 이미 풀어 둔 Maven 배포 파일은 체크섬을 다시 확인하지 않는다"

# 5. 체크섬 없이 Maven 래퍼를 다시 만들면 distributionSha256Sum 줄이 사라진다.
copy_project maven-hello "$TMP/m-339"
(cd "$TMP/m-339" && MAVEN_USER_HOME="$TMP/m2" ./mvnw -B -q wrapper:wrapper -Dmaven=3.9.16)
grep -q "apache-maven-3.9.16-bin.zip" "$TMP/m-339/.mvn/wrapper/maven-wrapper.properties" || { echo "Maven 버전이 바뀌지 않았다"; exit 1; }
if grep -q distributionSha256Sum "$TMP/m-339/.mvn/wrapper/maven-wrapper.properties"; then
  echo "distributionSha256Sum 줄이 남아 있다"; exit 1
fi
echo "[ok] Maven 래퍼를 다시 만들면 체크섬 줄이 사라진다"

# 6. 줄바꿈 문자를 CRLF 로 바꾼 mvnw 는 실행되지 않는다.
copy_project maven-hello "$TMP/m-crlf"
perl -pi -e 's/\n/\r\n/' "$TMP/m-crlf/mvnw"
expect_fail "CRLF 로 바꾼 mvnw" "bad interpreter" bash -c "cd '$TMP/m-crlf' && ./mvnw -v"

# 7. Gradle 래퍼로 빌드한다. 데몬은 gradle-daemon-jvm.properties 에 적힌 Java 25 로 실행된다.
out=$(cd gradle-hello && ./gradlew -v)
grep -q "^Gradle 9.9.3" <<<"$out" || { echo "$out"; exit 1; }
grep -q "Daemon JVM:    Compatible with Java 25, any vendor, nativeImageCapable=false (from gradle/gradle-daemon-jvm.properties)" <<<"$out" \
  || { echo "데몬 JVM 설정이 적용되지 않았다"; echo "$out"; exit 1; }
echo "[ok] 데몬 JVM 은 gradle-daemon-jvm.properties 를 따른다"
(cd gradle-hello && ./gradlew -q --no-daemon build)
expect_major gradle-hello/build/classes/java/main/demo/Hello.class 69

# 8. 래퍼 JAR 의 SHA-256 이 Gradle 팀이 공개한 값과 같은지 확인한다.
[ "$(curl -fsSL https://services.gradle.org/distributions/gradle-9.9.3-wrapper.jar.sha256)" = \
  "$(sha 256 gradle-hello/gradle/wrapper/gradle-wrapper.jar)" ] \
  || { echo "gradle-wrapper.jar 의 SHA-256 이 공개된 값과 다르다"; exit 1; }
grep -q "^distributionSha256Sum=$GRADLE_SUM$" gradle-hello/gradle/wrapper/gradle-wrapper.properties \
  && [ "$(curl -fsSL https://services.gradle.org/distributions/gradle-9.9.3-bin.zip.sha256)" = "$GRADLE_SUM" ] \
  || { echo "gradle-wrapper.properties 의 체크섬이 공개된 값과 다르다"; exit 1; }
echo "[ok] Gradle 래퍼 JAR 와 배포 파일 체크섬"

# 9. Gradle 체크섬을 한 글자 바꾸면, 빈 GRADLE_USER_HOME 에서 래퍼가 멈춘다.
copy_project gradle-hello "$TMP/g-bad"
sed -i.bak 's/^distributionSha256Sum=4/distributionSha256Sum=0/' "$TMP/g-bad/gradle/wrapper/gradle-wrapper.properties"
expect_fail "Gradle 래퍼 체크섬 불일치" "Verification of Gradle distribution failed!" \
  bash -c "cd '$TMP/g-bad' && GRADLE_USER_HOME='$TMP/gh-bad' ./gradlew --no-daemon build"
out=$(cd "$TMP/g-bad" && GRADLE_USER_HOME="$TMP/gh-bad" ./gradlew --no-daemon build 2>&1 || true)
grep -q "Expected checksum: '0f2135b7" <<<"$out" && grep -q "Actual checksum:   '4f2135b7" <<<"$out" \
  || { echo "설정한 값과 계산한 값이 함께 출력되지 않았다"; echo "$out" | tail -20; exit 1; }
echo "[ok] Gradle 래퍼는 설정한 값과 계산한 값을 함께 출력한다"
# 이미 풀어 둔 배포 파일(기본 GRADLE_USER_HOME)은 다시 확인하지 않는다.
(cd "$TMP/g-bad" && ./gradlew -q --no-daemon help >/dev/null)
echo "[ok] 이미 풀어 둔 Gradle 배포 파일은 체크섬을 다시 확인하지 않는다"

# 10. 체크섬 없이 버전만 바꾸면 wrapper 태스크가 실패하고, 설정 파일은 그대로다.
copy_project gradle-hello "$TMP/g-ver"
cp "$TMP/g-ver/gradle/wrapper/gradle-wrapper.properties" "$TMP/before.properties"
expect_fail "체크섬 없이 Gradle 버전 바꾸기" \
  "gradle-wrapper.properties contains distributionSha256Sum property, but the wrapper configuration does not have one." \
  bash -c "cd '$TMP/g-ver' && ./gradlew --no-daemon :wrapper --gradle-version 9.9.2"
cmp -s "$TMP/before.properties" "$TMP/g-ver/gradle/wrapper/gradle-wrapper.properties" || { echo "설정 파일이 바뀌었다"; exit 1; }
# 같은 버전으로 다시 실행하면 기존 체크섬 줄이 남는다.
(cd "$TMP/g-ver" && ./gradlew -q --no-daemon :wrapper --gradle-version 9.9.3)
grep -q "^distributionSha256Sum=$GRADLE_SUM$" "$TMP/g-ver/gradle/wrapper/gradle-wrapper.properties" || { echo "체크섬 줄이 사라졌다"; exit 1; }
echo "[ok] 같은 버전으로 다시 만들면 체크섬 줄이 남는다"

# 11. Gradle 8.14.8 래퍼에서 9.9.3 으로 바꾸면, 첫 실행은 설정 파일만, 두 번째 실행은 래퍼 JAR 까지 바꾼다.
copy_project gradle-hello "$TMP/g-up"
(cd "$TMP/g-up" && ./gradlew -q --no-daemon :wrapper --gradle-version 8.14.8 --gradle-distribution-sha256-sum "$GRADLE_8_SUM")
(cd "$TMP/g-up" && ./gradlew -q --no-daemon :wrapper --gradle-version 8.14.8 --gradle-distribution-sha256-sum "$GRADLE_8_SUM")
jar8=$(sha 256 "$TMP/g-up/gradle/wrapper/gradle-wrapper.jar")
[ "$jar8" = "$(curl -fsSL https://services.gradle.org/distributions/gradle-8.14.8-wrapper.jar.sha256)" ] \
  || { echo "8.14.8 래퍼 JAR 로 바뀌지 않았다"; exit 1; }
(cd "$TMP/g-up" && ./gradlew -q --no-daemon :wrapper --gradle-version 9.9.3 --gradle-distribution-sha256-sum "$GRADLE_SUM")
grep -q "gradle-9.9.3-bin.zip" "$TMP/g-up/gradle/wrapper/gradle-wrapper.properties" || { echo "설정 파일의 버전이 바뀌지 않았다"; exit 1; }
[ "$(sha 256 "$TMP/g-up/gradle/wrapper/gradle-wrapper.jar")" = "$jar8" ] \
  || { echo "첫 실행에서 래퍼 JAR 가 바뀌었다"; exit 1; }
(cd "$TMP/g-up" && ./gradlew -q --no-daemon :wrapper --gradle-version 9.9.3 --gradle-distribution-sha256-sum "$GRADLE_SUM")
cmp -s "$TMP/g-up/gradle/wrapper/gradle-wrapper.jar" gradle-hello/gradle/wrapper/gradle-wrapper.jar \
  || { echo "두 번째 실행 뒤에도 9.9.3 래퍼 JAR 가 아니다"; exit 1; }
echo "[ok] wrapper 태스크를 두 번 실행해야 래퍼 JAR 까지 바뀐다"

# 12. JDK 내려받기 저장소(Foojay 플러그인) 없이 updateDaemonJvm 을 실행하면 실패한다.
copy_project gradle-hello "$TMP/g-nofoojay"
printf "rootProject.name = 'hello'\n" > "$TMP/g-nofoojay/settings.gradle"
expect_fail "Foojay 플러그인 없이 updateDaemonJvm" "No toolchain download repositories configured" \
  bash -c "cd '$TMP/g-nofoojay' && ./gradlew --no-daemon updateDaemonJvm --jvm-version=25"

echo "02-wrapper 통과"
