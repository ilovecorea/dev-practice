#!/bin/bash
# 6편 BOM 실습 검사.
# 실습 라이브러리와 BOM 을 이 폴더의 repo/ 에 설치한 뒤, Maven 과 Gradle 프로젝트에서 글의 명령을 실행하고
# 선택된 버전, 실행 결과, 일부러 실패시키는 예의 오류 문구가 글과 같은지 확인한다.
# Maven 은 .mvn/maven.config 에 따라 ~/.m2 대신 repo/ 를 로컬 저장소로 쓴다.
# egov/ 의 예는 표준프레임워크 Maven 저장소(maven.egovframe.go.kr)에서 BOM 을 내려받는다.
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
  $MVN -q compile dependency:build-classpath -Dmdep.outputFile=cp.txt
  java -cp "target/classes:$(cat cp.txt)" app.App
}
# Maven 프로젝트의 트리에서 util 이 기대한 버전으로 정해지고, 실행 결과가 맞는지 확인한다.
#   mvn_case <폴더> <트리에 있어야 할 문구> ok|fail
mvn_case() {
  echo "--- $1"
  cd "$ROOT/$1"
  $MVN dependency:tree -Dverbose >"$OUT/t" 2>&1
  has "$OUT/t" "$2"
  if [ "$3" = ok ]; then
    mvn_run >"$OUT/r" 2>&1
    has "$OUT/r" "near uses util 2.0"
    has "$OUT/r" "Hello, deep"
  else
    must_fail "$OUT/r" mvn_run
    has "$OUT/r" "java.lang.NoSuchMethodError: 'java.lang.String util.Util.hello(java.lang.String)'"
  fi
}

echo "--- 실습 라이브러리와 BOM 설치"
bash install-libs.sh

echo "=== Maven: 표 2"
mvn_case m-app            "demo:util:jar:2.0:compile (version managed from 1.0)" ok
mvn_case m-app-project-dm "demo:util:jar:1.0:compile (version managed from 1.0)" fail
mvn_case m-app-old-first  "demo:util:jar:1.0:compile (version managed from 1.0)" fail
mvn_case m-app-demo-first "demo:util:jar:2.0:compile (version managed from 1.0)" ok
mvn_case m-app-direct     "\- demo:util:jar:2.0:compile" ok
mvn_case m-app-old-bom    "demo:util:jar:1.0:compile (version managed from 1.0)" fail

echo "--- m-app-version: 버전 없이 선언해도 BOM 의 2.0"
cd "$ROOT/m-app-version"
$MVN dependency:tree >"$OUT/t" 2>&1
has "$OUT/t" "demo:util:jar:2.0:compile"

echo "--- m-app-no-bom: BOM 이 없으면 POM 을 읽는 단계에서 실패"
cd "$ROOT/m-app-no-bom"
must_fail "$OUT/t" $MVN dependency:tree
has "$OUT/t" "'dependencies.dependency.version' for demo:util:jar is missing. @ line 19, column 17"

echo "=== Gradle"
echo "--- g-app: platform 이 낮은 버전을 올린다"
cd "$ROOT/g-app"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
has "$OUT/t" "demo:util:2.0 (c)"
has "$OUT/t" "demo:util:1.0 -> 2.0"
$GRADLE dependencyInsight --dependency demo:util --configuration runtimeClasspath >"$OUT/i" 2>&1
has "$OUT/i" "By constraint"
has "$OUT/i" "By conflict resolution: between versions 2.0 and 1.0"

echo "--- g-app-old-bom: platform 은 높은 버전을 내리지 못한다"
cd "$ROOT/g-app-old-bom"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
has "$OUT/t" "demo:util:1.0 -> 2.0 (c)"
$GRADLE run >"$OUT/r" 2>&1
has "$OUT/r" "Hello, deep"

echo "--- g-app-version / g-app-no-bom: 버전 생략"
cd "$ROOT/g-app-version"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
has "$OUT/t" "demo:util -> 2.0"
cd "$ROOT/g-app-no-bom"
must_fail "$OUT/c" $GRADLE compileJava
has "$OUT/c" "Could not find demo:util:."

echo "--- g-app-enforced: enforcedPlatform 이 버전을 낮춘다"
cd "$ROOT/g-app-enforced"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
has "$OUT/t" "demo:old-bom:{strictly 1.0} -> 1.0"
has "$OUT/t" "demo:util:2.0 -> 1.0"
$GRADLE dependencyInsight --dependency demo:util --configuration runtimeClasspath >"$OUT/i" 2>&1
has "$OUT/i" "Forced"
must_fail "$OUT/r" $GRADLE run
has "$OUT/r" "java.lang.NoSuchMethodError"

echo "--- g-app-spring-dm: 의존성 관리 플러그인이 BOM 의 버전을 그대로 적용한다"
cd "$ROOT/g-app-spring-dm"
$GRADLE dependencies --configuration runtimeClasspath >"$OUT/t" 2>&1
has "$OUT/t" "demo:util:2.0 -> 1.0"
$GRADLE dependencyInsight --dependency demo:util --configuration runtimeClasspath >"$OUT/i" 2>&1
has "$OUT/i" "demo:util:1.0 (selected by rule)"
must_fail "$OUT/r" $GRADLE run
has "$OUT/r" "java.lang.NoSuchMethodError"

echo "--- team-bom 을 Gradle 로 만들어 Maven 에서 가져온다"
cd "$ROOT/team-bom"
$GRADLE publish
has "$ROOT/repo/demo/team-bom/1.0/team-bom-1.0.pom" "<packaging>pom</packaging>"
test -f "$ROOT/repo/demo/team-bom/1.0/team-bom-1.0.module"
cd "$ROOT/m-team"
$MVN dependency:tree -Dverbose >"$OUT/t" 2>&1
has "$OUT/t" "demo:lib-near:jar:1.0:compile"
has "$OUT/t" "demo:util:jar:2.0:compile (version managed from 1.0)"

echo "=== 표준프레임워크: 표 3"
# 선택된 spring-webmvc 와 spring-core 의 버전을 확인한다.
egov_mvn() {
  echo "--- egov/$1"
  cd "$ROOT/egov/$1"
  $MVN dependency:tree >"$OUT/t" 2>&1
  has "$OUT/t" "org.springframework:spring-webmvc:jar:$2:compile"
  has "$OUT/t" "org.springframework:spring-core:jar:$2:compile"
}
egov_mvn m-web-parent       6.2.19-egov.2
egov_mvn m-web-parent-boot  6.2.19
egov_mvn m-web-parent-order 6.2.19-egov.2
egov_mvn m-boot-parent      6.2.19-egov.2
egov_gradle() {
  echo "--- egov/$1"
  cd "$ROOT/egov/$1"
  $GRADLE dependencyInsight --dependency org.springframework:spring-webmvc --configuration runtimeClasspath >"$OUT/i" 2>&1
  has "$OUT/i" "$2"
}
egov_gradle g-platform  "By conflict resolution: between versions 6.2.19 and 6.2.19-egov.2"
egov_gradle g-enforced  "org.springframework:spring-webmvc:6.2.19-egov.2"
egov_gradle g-enforced  "Forced"
egov_gradle g-spring-dm "org.springframework:spring-webmvc:6.2.19-egov.2 (selected by rule)"

echo "6편 검사 통과"
