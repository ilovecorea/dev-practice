#!/usr/bin/env bash
# 4편(폐쇄망 빌드) 실습 폴더의 자동 검사.
# Nexus 없이 확인할 수 있는 것만 실행한다. Nexus가 필요한 단계는 README.md 에 있다.
#   1) Maven: go-offline 만으로는 -o 빌드가 surefire-junit-platform 에서 멈추고,
#             온라인으로 한 번 빌드한 뒤에는 -o 빌드가 성공한다
#   2) Gradle: 한 번 빌드한 뒤 --offline 빌드가 성공하고, 캐시에 없는 Guava를 더하면 실패한다
#   3) Gradle: 설치되지 않은 Java 23을 툴체인으로 요구하면 실패한다
#   4) 배포판 체크섬 확인, Wrapper의 체크섬 검사(Gradle, Maven), gradle wrapper 의 주소 확인
#   5) 반입 스크립트(export_assets.py, import_assets.py)를 흉내 낸 Nexus 서버로 확인
# Maven Central, Gradle Plugin Portal, 배포판 서버에 접속할 수 있어야 한다. 결과물은 build/ci 에만 남긴다.
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
WORK="$HERE/build/ci"
rm -rf "$WORK"
mkdir -p "$WORK"
M2="$WORK/m2"           # 기관 아티팩트(부모 POM, convention plugin, 카탈로그)를 넣는 로컬 저장소
INIT="$HERE/ci/central-repos.init.gradle"

# 실패해야 하는 명령을 실행하고, 실제로 실패했는지와 출력에 기대한 문구가 있는지 확인한다.
# 사용법: expect_fail "<기대 문구>" <명령...>
expect_fail() {
  local want="$1"; shift
  local log="$WORK/expect-fail.log"
  if "$@" >"$log" 2>&1; then
    echo "실패해야 하는 명령이 성공했다: $*"; exit 1
  fi
  if ! grep -qF -- "$want" "$log"; then
    echo "기대한 오류 문구가 없다: $want"; tail -40 "$log"; exit 1
  fi
  echo "  기대한 대로 실패: $want"
}

# 성공해야 하는 명령을 실행하고, 출력에 기대한 문구가 있는지 확인한다.
expect_ok() {
  local want="$1"; shift
  local log="$WORK/expect-ok.log"
  if ! "$@" >"$log" 2>&1; then
    echo "명령이 실패했다: $*"; tail -40 "$log"; exit 1
  fi
  if ! grep -qF -- "$want" "$log"; then
    echo "기대한 문구가 없다: $want"; tail -40 "$log"; exit 1
  fi
  echo "  성공: $want"
}

echo "== 기관 아티팩트 준비(corp-parent 설치, convention plugin과 카탈로그 배포)"
(cd "$HERE/corp-parent" && ./mvnw -B -q -Dmaven.repo.local="$M2" install)
(cd "$HERE/corp-conventions" && ./gradlew --no-daemon -q -Dmaven.repo.local="$M2" publishToMavenLocal)
(cd "$HERE/corp-catalog" && ./gradlew --no-daemon -q -Dmaven.repo.local="$M2" publishToMavenLocal)

echo "== Maven: go-offline 뒤 -o 빌드는 surefire-junit-platform 이 없어 실패"
# 새 로컬 저장소에는 기관 부모 POM만 넣는다(폐쇄망에서 사내 저장소에 배포해 둔 상태와 같다).
M2GO="$WORK/m2go"
mkdir -p "$M2GO/com/example/build"
cp -R "$M2/com/example/build/corp-parent" "$M2GO/com/example/build/"
cd "$HERE/deposit-app"
expect_ok "BUILD SUCCESS" ./mvnw -B -Dmaven.repo.local="$M2GO" \
  org.apache.maven.plugins:maven-dependency-plugin:3.11.0:go-offline
expect_fail "org.apache.maven.surefire:surefire-junit-platform:jar:3.6.1 (absent)" \
  ./mvnw -B -o -Dmaven.repo.local="$M2GO" clean package

echo "== Maven: 온라인으로 한 번 빌드한 뒤에는 -o 빌드 성공"
expect_ok "BUILD SUCCESS" ./mvnw -B -Dmaven.repo.local="$M2GO" clean package
expect_ok "Tests run: 1, Failures: 0, Errors: 0, Skipped: 0" \
  ./mvnw -B -o -Dmaven.repo.local="$M2GO" clean package
cd "$HERE"

echo "== 배포판 내려받기와 공식 체크섬 비교"
DIST="$WORK/dist"
expect_ok "Gradle SHA-256 일치" bash "$HERE/dist/fetch-dists.sh" "$DIST"
# wrapper-airgap 에 적은 체크섬이 실제 배포판의 SHA-256과 같은지 확인한다.
G_SUM=$(sed -n 's/^distributionSha256Sum=//p' "$HERE/wrapper-airgap/gradle-wrapper.properties")
M_SUM=$(sed -n 's/^distributionSha256Sum=//p' "$HERE/wrapper-airgap/maven-wrapper.properties")
[ "$G_SUM" = "$(shasum -a 256 "$DIST/gradle-9.9.3-bin.zip" | cut -d' ' -f1)" ]
[ "$M_SUM" = "$(shasum -a 256 "$DIST/apache-maven-3.10.2-bin.zip" | cut -d' ' -f1)" ]
echo "  wrapper-airgap 의 체크섬이 배포판과 같다"

# 업무 프로젝트를 복사해, Wrapper 배포판 주소를 Nexus 대신 내려받은 파일(file:)로 바꾼다.
# 체크섬과 나머지 값은 wrapper-airgap 의 파일 그대로다.
APP="$WORK/app"
mkdir -p "$APP"
cp -R "$HERE/deposit-app/." "$APP/"
rm -rf "$APP/build" "$APP/.gradle" "$APP/target"
set_gradle_wrapper() {   # $1: 체크섬
  sed -e "s#^distributionUrl=.*#distributionUrl=file\\\\:$DIST/gradle-9.9.3-bin.zip#" \
      -e "s#^distributionSha256Sum=.*#distributionSha256Sum=$1#" \
      "$HERE/wrapper-airgap/gradle-wrapper.properties" > "$APP/gradle/wrapper/gradle-wrapper.properties"
}
# Maven 래퍼는 wget 이 있으면 wget 으로 받는데(Ubuntu), wget 은 file:// 주소를 받지 못한다.
# 그래서 배포판 폴더를 작은 HTTP 서버로 열어 Nexus 처럼 http 주소로 받게 한다.
PORT=$(python3 -c 'import socket;s=socket.socket();s.bind(("127.0.0.1",0));print(s.getsockname()[1])')
python3 -m http.server "$PORT" --bind 127.0.0.1 --directory "$DIST" >/dev/null 2>&1 &
DIST_SERVER=$!
trap 'kill "$DIST_SERVER" 2>/dev/null || true' EXIT
for _ in 1 2 3 4 5 6 7 8 9 10; do
  python3 -c "import urllib.request;urllib.request.urlopen('http://127.0.0.1:$PORT/')" 2>/dev/null && break
  sleep 0.5
done
set_maven_wrapper() {    # $1: 체크섬
  sed -e "s#^distributionUrl=.*#distributionUrl=http://127.0.0.1:$PORT/apache-maven-3.10.2-bin.zip#" \
      -e "s#^distributionSha256Sum=.*#distributionSha256Sum=$1#" \
      "$HERE/wrapper-airgap/maven-wrapper.properties" > "$APP/.mvn/wrapper/maven-wrapper.properties"
}
BAD_G="00${G_SUM:2}"
BAD_M="00${M_SUM:2}"

echo "== Wrapper: 체크섬의 앞 두 글자를 바꾸면 배포판을 쓰지 않고 멈춤"
cd "$APP"
set_gradle_wrapper "$BAD_G"
GRADLE_USER_HOME="$WORK/gh-bad" expect_fail "Verification of Gradle distribution failed!" ./gradlew --no-daemon -v
set_maven_wrapper "$BAD_M"
MAVEN_USER_HOME="$WORK/mw-bad" expect_fail "Failed to validate Maven distribution SHA-256" ./mvnw -v
set_maven_wrapper "$M_SUM"
MAVEN_USER_HOME="$WORK/mw-ok" expect_ok "Apache Maven 3.10.2" ./mvnw -v
set_gradle_wrapper "$G_SUM"

echo "== Gradle: 한 번 빌드한 뒤 --offline 빌드 성공"
# 새 Gradle 캐시 폴더를 써서, 이 검사에서 받은 파일만 캐시에 있게 한다.
export GRADLE_USER_HOME="$WORK/gh"
G=(./gradlew --no-daemon --console=plain -Dmaven.repo.local="$M2" -I "$INIT")
expect_ok "Welcome to Gradle 9.9.3!" "${G[@]}" clean build
expect_ok "BUILD SUCCESSFUL" "${G[@]}" clean build --offline

echo "== Gradle: 캐시에 없는 Guava를 더하면 --offline 빌드 실패"
cp build.gradle build.gradle.orig
printf '\ndependencies {\n    implementation "com.google.guava:guava:33.5.0-jre"\n}\n' >> build.gradle
expect_fail "No cached version of com.google.guava:guava:33.5.0-jre available for offline mode." \
  "${G[@]}" clean build --offline

echo "== Gradle: 설치되지 않은 Java 23 툴체인을 요구하면 실패"
cp build.gradle.orig build.gradle
printf '\njava {\n    toolchain {\n        languageVersion = JavaLanguageVersion.of(23)\n    }\n}\n' >> build.gradle
expect_fail "Toolchain download repositories have not been configured." "${G[@]}" clean build
grep -qF "matching: {languageVersion=23" "$WORK/expect-fail.log"
cp build.gradle.orig build.gradle

echo "== Gradle: --no-validate-url 없이 접속할 수 없는 배포판 주소를 주면 wrapper 태스크 실패"
# 글에서는 익명 접근을 막은 Nexus라서(401) 실패했다. 여기서는 Nexus가 없어서(접속 거부) 실패하지만 문구는 같다.
# 지금의 Wrapper 설정에 validateDistributionUrl=false 가 있으면 wrapper 태스크도 확인을 건너뛰므로,
# 확인이 켜진 기본 설정(배포판 주소만 file: 로 바꾼 것)으로 되돌린 뒤 실행한다.
sed "s#^distributionUrl=.*#distributionUrl=file\\\\:$DIST/gradle-9.9.3-bin.zip#" \
  "$HERE/deposit-app/gradle/wrapper/gradle-wrapper.properties" > gradle/wrapper/gradle-wrapper.properties
expect_fail "Test of distribution url http://localhost:8081/repository/build-dist/gradle/gradle-9.9.3-bin.zip failed." \
  "${G[@]}" wrapper --gradle-version 9.9.3 \
    --gradle-distribution-url http://localhost:8081/repository/build-dist/gradle/gradle-9.9.3-bin.zip \
    --gradle-distribution-sha256-sum "$G_SUM"
cd "$HERE"

echo "== 반입 스크립트(흉내 낸 Nexus 서버로)"
python3 -I "$HERE/ci/test_transfer.py" "$HERE/export_assets.py" "$HERE/import_assets.py" "$WORK/transfer"

echo "모든 검사 통과"
