#!/usr/bin/env bash
# 3편(Nexus 사내 저장소) 실습 폴더의 자동 검사.
# Nexus 없이 확인할 수 있는 것만 실행한다. Nexus가 필요한 단계는 README.md 에 있다.
#   1) Maven: corp-parent 설치와 배포(폴더 저장소로), deposit-app 빌드
#   2) Gradle: convention plugin과 버전 카탈로그를 로컬 저장소에 배포하고 deposit-app 빌드
#   3) Gradle: 계정 속성이 없을 때, http 주소를 허용하지 않을 때의 오류 문구
# Maven Central과 Gradle Plugin Portal에 접속할 수 있어야 한다. 결과물은 build/ci 에만 남긴다.
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
WORK="$HERE/build/ci"
rm -rf "$WORK"
mkdir -p "$WORK"
M2="$WORK/m2"   # 이 검사에서만 쓰는 Maven 로컬 저장소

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

echo "== Maven: corp-parent 설치"
(cd "$HERE/corp-parent" && ./mvnw -B -q -Dmaven.repo.local="$M2" install)

echo "== Maven: corp-parent 배포(Nexus 대신 폴더 저장소)"
(cd "$HERE/corp-parent" && ./mvnw -B -Dmaven.repo.local="$M2" deploy \
  -DaltDeploymentRepository=local::file://"$WORK/deploy-repo" >"$WORK/deploy.log" 2>&1) \
  || { tail -40 "$WORK/deploy.log"; exit 1; }
grep -q 'deploy:3.2.0:deploy' "$WORK/deploy.log"
test -f "$WORK/deploy-repo/com/example/build/corp-parent/1.0.0/corp-parent-1.0.0.pom"

echo "== Maven: deposit-app 빌드"
(cd "$HERE/deposit-app" && ./mvnw -B -Dmaven.repo.local="$M2" clean package >"$WORK/maven-app.log" 2>&1) \
  || { tail -40 "$WORK/maven-app.log"; exit 1; }
grep -q 'Tests run: 1, Failures: 0, Errors: 0, Skipped: 0' "$WORK/maven-app.log"
grep -q 'enforcer:3.7.0:enforce (enforce-build-env) @ deposit-app' "$WORK/maven-app.log"

echo "== Gradle: convention plugin과 버전 카탈로그를 로컬 저장소에 배포"
(cd "$HERE/corp-conventions" && ./gradlew --no-daemon -q -Dmaven.repo.local="$M2" publishToMavenLocal)
(cd "$HERE/corp-catalog" && ./gradlew --no-daemon -q -Dmaven.repo.local="$M2" publishToMavenLocal)
test -f "$M2/corp/java-conventions/corp.java-conventions.gradle.plugin/1.0.0/corp.java-conventions.gradle.plugin-1.0.0.pom"
grep -q 'commons-text = {group = "org.apache.commons", name = "commons-text", version = "1.15.0" }' \
  "$M2/com/example/build/corp-catalog/1.0.0/corp-catalog-1.0.0.toml"

echo "== Gradle: deposit-app 빌드(초기화 스크립트로 Nexus 대신 로컬 저장소와 Central 사용)"
(cd "$HERE/deposit-app" && ./gradlew --no-daemon --console=plain -Dmaven.repo.local="$M2" \
  -I "$HERE/ci/central-repos.init.gradle" clean build >"$WORK/gradle-app.log" 2>&1) \
  || { tail -40 "$WORK/gradle-app.log"; exit 1; }
grep -q 'BUILD SUCCESSFUL' "$WORK/gradle-app.log"

echo "== Gradle: 계정 속성이 없으면 Nexus에 접속하기 전에 실패"
(cd "$HERE/deposit-app" && unset ORG_GRADLE_PROJECT_nexusUsername ORG_GRADLE_PROJECT_nexusPassword \
  && expect_fail "The following Gradle properties are missing for 'nexus' credentials:" \
       ./gradlew --no-daemon --console=plain build)

echo "== Gradle: allowInsecureProtocol 을 지우면 http 저장소를 쓸 수 없음"
rm -rf "$WORK/insecure"
mkdir -p "$WORK/insecure"
cp -R "$HERE/deposit-app/." "$WORK/insecure/"
rm -rf "$WORK/insecure/build" "$WORK/insecure/.gradle" "$WORK/insecure/target"
sed -i.bak '/allowInsecureProtocol/d' "$WORK/insecure/settings.gradle"
(cd "$WORK/insecure" && ORG_GRADLE_PROJECT_nexusUsername=dev ORG_GRADLE_PROJECT_nexusPassword=dummy \
  expect_fail "Using insecure protocols with repositories, without explicit opt-in, is unsupported." \
    ./gradlew --no-daemon --console=plain build)

echo "모든 검사 통과"
