#!/bin/bash
# 5편 의존성 충돌 실습 검사.
# 실습 라이브러리를 이 폴더의 repo/ 에 설치한 뒤, Maven 과 Gradle 프로젝트에서 글의 명령을 실행하고
# 선택된 버전, 실행 결과, 일부러 실패시키는 예의 오류 문구가 글과 같은지 확인한다.
# Maven 은 .mvn/maven.config 에 따라 ~/.m2 대신 repo/ 를 로컬 저장소로 쓴다.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT

MVN="$ROOT/mvnw -B"
GRADLE="$ROOT/gradlew --no-daemon -q"

# 출력 파일에 문구가 있는지 확인한다. 없으면 출력을 보여 주고 실패한다.
has() {
  if ! grep -qF -- "$2" "$1"; then
    echo "기대한 문구가 없다: $2"; cat "$1"; exit 1
  fi
}
# 명령이 실패해야 하는 예. 성공하면 검사가 실패한다.
must_fail() {
  local log=$1; shift
  if "$@" >"$log" 2>&1; then
    echo "실패해야 하는 명령이 성공했다: $*"; cat "$log"; exit 1
  fi
}
# Maven 프로젝트를 컴파일하고 dependency:build-classpath 로 얻은 클래스패스로 app.App 을 실행한다.
mvn_run() {
  $MVN -q "$@" compile dependency:build-classpath -Dmdep.outputFile=cp.txt
  java -cp "target/classes:$(cat cp.txt)" app.App
}

echo "--- 실습 라이브러리 설치"
bash install-libs.sh

echo "--- m-app: Maven 은 가까운 util:1.0 을 고르고 실행 중에 NoSuchMethodError"
cd "$ROOT/m-app"
$MVN dependency:tree -Dverbose >"$OUT/t" 2>&1
has "$OUT/t" "(demo:util:jar:2.0:compile - omitted for conflict with 1.0)"
must_fail "$OUT/r" mvn_run
has "$OUT/r" "near uses util 1.0"
has "$OUT/r" "java.lang.NoSuchMethodError: 'java.lang.String util.Util.hello(java.lang.String)'"
has "$OUT/r" "at deep.Deep.greet(Deep.java:7)"

echo "--- 같은 깊이에서는 먼저 선언한 쪽"
cd "$ROOT/m-order-near-first"
$MVN dependency:tree -Dverbose >"$OUT/t" 2>&1
has "$OUT/t" "(demo:util:jar:2.0:compile - omitted for conflict with 1.0)"
cd "$ROOT/m-order-deep-first"
$MVN dependency:tree -Dverbose >"$OUT/t" 2>&1
has "$OUT/t" "(demo:util:jar:1.0:compile - omitted for conflict with 2.0)"

echo "--- m-app-enforcer: 두 규칙 모두 실패"
cd "$ROOT/m-app-enforcer"
must_fail "$OUT/v" $MVN validate
has "$OUT/v" "Require upper bound dependencies error for demo:util:1.0. Paths to dependency are:"
has "$OUT/v" "DependencyConvergence failed"

echo "--- m-app-direct: requireUpperBoundDeps 통과, dependencyConvergence 실패, 실행 성공"
cd "$ROOT/m-app-direct"
must_fail "$OUT/v" $MVN validate
has "$OUT/v" "RequireUpperBoundDeps passed"
has "$OUT/v" "DependencyConvergence failed"
mvn_run -Denforcer.skip=true >"$OUT/r" 2>&1
has "$OUT/r" "near uses util 2.0"
has "$OUT/r" "Hello, deep"

echo "--- m-app-exclude: 두 규칙 통과, 실행 성공"
cd "$ROOT/m-app-exclude"
$MVN validate >"$OUT/v" 2>&1
has "$OUT/v" "DependencyConvergence passed"
mvn_run >"$OUT/r" 2>&1
has "$OUT/r" "Hello, deep"

echo "--- g-app: Gradle 은 높은 util:2.0 을 고르고 실행 성공"
cd "$ROOT/g-app"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
has "$OUT/t" "demo:util:1.0 -> 2.0"
$GRADLE dependencyInsight --dependency demo:util --configuration runtimeClasspath >"$OUT/i" 2>&1
has "$OUT/i" "By conflict resolution: between versions 2.0 and 1.0"
$GRADLE run >"$OUT/r" 2>&1
has "$OUT/r" "near uses util 2.0"
has "$OUT/r" "Hello, deep"

echo "--- g-app-new: util:3.0 이 선택되어 lib-near 에서 NoSuchMethodError"
cd "$ROOT/g-app-new"
must_fail "$OUT/r" $GRADLE run
has "$OUT/r" "Hello, new"
has "$OUT/r" "java.lang.NoSuchMethodError: 'java.lang.String util.Util.version()'"

echo "--- g-app-fail: failOnVersionConflict 로 빌드 실패"
cd "$ROOT/g-app-fail"
must_fail "$OUT/c" $GRADLE compileJava
has "$OUT/c" "root project 'g-app' > demo:lib-near:1.0"
has "$OUT/c" "Conflict found for module 'demo:util': between versions 2.0 and 1.0"

echo "--- g-app-exclude: lib-near 아래 util 제외, 실행 성공"
cd "$ROOT/g-app-exclude"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
# lib-near 바로 다음 줄이 lib-mid 이면 lib-near 아래에 util 이 없다는 뜻이다.
if [ "$(grep -A1 -F -- "+--- demo:lib-near:1.0" "$OUT/t" | tail -1)" != "\--- demo:lib-mid:1.0" ]; then
  echo "lib-near 아래에 util 이 남아 있다"; cat "$OUT/t"; exit 1
fi
$GRADLE run >"$OUT/r" 2>&1
has "$OUT/r" "Hello, deep"

echo "--- g-app-strict: util 을 1.0 으로 낮춰 NoSuchMethodError"
cd "$ROOT/g-app-strict"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
has "$OUT/t" "demo:util:2.0 -> 1.0"
must_fail "$OUT/r" $GRADLE run
has "$OUT/r" "java.lang.NoSuchMethodError: 'java.lang.String util.Util.hello(java.lang.String)'"

echo "5편 검사 통과"
