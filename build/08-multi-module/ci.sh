#!/bin/bash
# 8편 멀티 모듈 실습을 Maven 과 Gradle 로 실행하고, 글에 실린 결과가 나오는지 확인한다.
#   bash ci.sh          표준프레임워크 저장소가 필요 없는 단계만 실행한다
#   EGOV=1 bash ci.sh   shop-egov(표준프레임워크 Boot Parent 아래의 멀티 모듈)도 함께 빌드한다
#
# 로컬 Maven 저장소는 임시 폴더를 쓴다. -pl 만 쓰면 실패하는 예는 로컬 저장소에 shop 모듈이 설치되어 있지 않아야
# 글과 같은 결과가 나오기 때문이다. 내 저장소를 쓰려면 M2_REPO=$HOME/.m2/repository bash ci.sh 로 실행한다.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
REPO=${M2_REPO:-$WORK/m2}

MVN=(./mvnw -B -ntp "-Dmaven.repo.local=$REPO")
GRADLE=(./gradlew --no-daemon --console=plain)

fail() { echo "실패: $*" >&2; exit 1; }
has() { grep -qF -- "$2" "$1" || { echo "--- $1"; cat "$1"; fail "'$2' 가 출력에 없다"; }; }
hasnt() { if grep -qF -- "$2" "$1"; then echo "--- $1"; cat "$1"; fail "'$2' 가 출력에 있다"; fi; }
must_fail() { local out=$1; shift; if "$@" >"$out" 2>&1; then cat "$out"; fail "성공하면 안 되는 명령이 성공했다: $*"; fi; }
run() { local out=$1; shift; "$@" >"$out" 2>&1 || { cat "$out"; fail "$*"; }; }
# 파일에서 문구 A 가 문구 B 보다 앞 줄에 나오는지 확인한다
before() {
  local a b
  a=$(grep -nF -- "$2" "$1" | head -1 | cut -d: -f1)
  b=$(grep -nF -- "$3" "$1" | head -1 | cut -d: -f1)
  [ -n "$a" ] && [ -n "$b" ] && [ "$a" -lt "$b" ] || { cat "$1"; fail "'$2' 가 '$3' 보다 앞에 없다"; }
}
step() { echo "--- $*"; }
CP=shop-app/target/shop-app-1.0.jar:shop-core/target/shop-core-1.0.jar:shop-common/target/shop-common-1.0.jar

cd "$ROOT/shop"

# 1. Maven 리액터 ---------------------------------------------------------------
step "Maven: 리액터의 빌드 순서"
run "$WORK/m-package.log" "${MVN[@]}" clean package
has "$WORK/m-package.log" "Reactor Build Order:"
before "$WORK/m-package.log" "shop-common                                                        [jar]" "shop-core                                                          [jar]"
before "$WORK/m-package.log" "shop-core                                                          [jar]" "shop-app                                                           [jar]"
has "$WORK/m-package.log" "BUILD SUCCESS"
[ "$(java -Dstdout.encoding=UTF-8 -cp "$CP" shop.app.Main)" = "합계: 3500원" ] || fail "실행 결과가 글과 다르다"

step "Maven: -pl 만 쓰면 실패한다(실패하는 것이 정상)"
run "$WORK/m-clean.log" "${MVN[@]}" clean
must_fail "$WORK/m-pl.log" "${MVN[@]}" -pl shop-app package
has "$WORK/m-pl.log" "Could not resolve dependencies for project demo:shop-app:jar:1.0"
has "$WORK/m-pl.log" "dependency: demo:shop-core:jar:1.0 (compile)"
# 모듈 폴더에서 빌드해도 같은 오류가 발생한다
(cd shop-app && must_fail "$WORK/m-sub.log" ../mvnw -B -ntp "-Dmaven.repo.local=$REPO" package)
has "$WORK/m-sub.log" "Could not resolve dependencies for project demo:shop-app:jar:1.0"

step "Maven: -am, -amd"
run "$WORK/m-am.log" "${MVN[@]}" -pl shop-app -am package
has "$WORK/m-am.log" "Building shop 1.0                                                  [1/4]"
has "$WORK/m-am.log" "Building shop-common 1.0                                           [2/4]"
has "$WORK/m-am.log" "Building shop-core 1.0                                             [3/4]"
has "$WORK/m-am.log" "Building shop-app 1.0                                              [4/4]"
run "$WORK/m-amd.log" "${MVN[@]}" -pl shop-common -amd package
has "$WORK/m-amd.log" "Building shop-common 1.0                                           [1/3]"
has "$WORK/m-amd.log" "Building shop-core 1.0                                             [2/3]"
has "$WORK/m-amd.log" "Building shop-app 1.0                                              [3/3]"

step "Maven: 컴파일 오류와 -rf 안내(실패하는 것이 정상)"
cp -R "$ROOT/shop" "$WORK/shop-err"
(
  cd "$WORK/shop-err"
  rm -rf target */target .gradle build */build buildSrc/build buildSrc/.gradle
  # Cart.java 9번째 줄의 plus 호출에 인자를 하나 더 넣어 컴파일 오류를 낸다
  sed 's/total = total.plus(price);/total = total.plus(price, price);/' shop-core/src/main/java/shop/core/Cart.java > "$WORK/Cart.java"
  mv "$WORK/Cart.java" shop-core/src/main/java/shop/core/Cart.java
  must_fail "$WORK/m-err.log" "${MVN[@]}" package
)
has "$WORK/m-err.log" "Cart.java:[9,22] method plus in record shop.common.Money cannot be applied to given types;"
grep -qE '^\[ERROR\] shop-core \.+ FAILURE' "$WORK/m-err.log" || fail "shop-core 가 FAILURE 가 아니다"
grep -qE '^\[INFO\] shop-app \.+ SKIPPED' "$WORK/m-err.log" || fail "shop-app 이 SKIPPED 가 아니다"
has "$WORK/m-err.log" "mvn <args> -rf :shop-core"

step "Maven: -rf 는 앞 순서의 모듈을 리액터에 넣지 않는다"
# 로컬 저장소에 shop-common 이 설치되어 있지 않으면, target 폴더가 남아 있어도 -rf 빌드는 실패한다(실패하는 것이 정상)
must_fail "$WORK/m-rf1.log" "${MVN[@]}" package -rf :shop-core
has "$WORK/m-rf1.log" "Could not resolve dependencies for project demo:shop-core:jar:1.0"
run "$WORK/m-clean2.log" "${MVN[@]}" clean
must_fail "$WORK/m-rf2.log" "${MVN[@]}" package -rf :shop-core
has "$WORK/m-rf2.log" "Could not resolve dependencies for project demo:shop-core:jar:1.0"
# 대신 고른 모듈과 앞뒤 모듈을 함께 빌드한다
run "$WORK/m-am-amd.log" "${MVN[@]}" -pl shop-core -am -amd package
has "$WORK/m-am-amd.log" "Building shop-common 1.0"
has "$WORK/m-am-amd.log" "Building shop-app 1.0"

step "Maven: install 한 뒤에는 -pl 만 써도, -rf 로도 빌드된다"
run "$WORK/m-install.log" "${MVN[@]}" install
run "$WORK/m-clean3.log" "${MVN[@]}" clean
run "$WORK/m-rf3.log" "${MVN[@]}" package -rf :shop-core
has "$WORK/m-rf3.log" "Building shop-core 1.0                                             [1/2]"
has "$WORK/m-rf3.log" "Building shop-app 1.0                                              [2/2]"
run "$WORK/m-pl2.log" "${MVN[@]}" -pl shop-app package

step "Maven: 병렬 빌드"
run "$WORK/m-T.log" "${MVN[@]}" -T 4 clean package
has "$WORK/m-T.log" "Using the MultiThreadedBuilder implementation with a thread count of 4"
run "$WORK/m-clean4.log" "${MVN[@]}" clean

# 2. Gradle 멀티 프로젝트 빌드 ---------------------------------------------------
step "Gradle: 프로젝트 등록과 빌드"
run "$WORK/g-projects.log" "${GRADLE[@]}" -q projects
has "$WORK/g-projects.log" "Root project 'shop'"
has "$WORK/g-projects.log" "+--- Project ':shop-app'"
has "$WORK/g-projects.log" "+--- Project ':shop-common'"
has "$WORK/g-projects.log" "\\--- Project ':shop-core'"
run "$WORK/g-build.log" "${GRADLE[@]}" clean build
before "$WORK/g-build.log" "> Task :buildSrc:jar" "> Task :shop-common:compileJava"
run "$WORK/g-run.log" "${GRADLE[@]}" -q :shop-app:run
has "$WORK/g-run.log" "합계: 3500원"

step "Gradle: implementation 으로 선언하면 shop-app 의 컴파일이 실패한다(실패하는 것이 정상)"
cp -R "$ROOT/shop" "$WORK/shop-impl"
(
  cd "$WORK/shop-impl"
  rm -rf .gradle build */build buildSrc/build buildSrc/.gradle target */target
  printf "plugins {\n    id 'shop.java-conventions'\n}\n\ndependencies {\n    implementation project(':shop-common')\n}\n" > shop-core/build.gradle
  must_fail "$WORK/g-impl.log" "${GRADLE[@]}" build
)
has "$WORK/g-impl.log" "> Task :shop-app:compileJava FAILED"
has "$WORK/g-impl.log" "Main.java:3: error: package shop.common does not exist"
has "$WORK/g-impl.log" "Main.java:9: error: cannot find symbol"

step "Gradle: 일부 프로젝트만 빌드"
run "$WORK/g-clean.log" "${GRADLE[@]}" clean
run "$WORK/g-app.log" "${GRADLE[@]}" :shop-app:build
has "$WORK/g-app.log" "> Task :shop-common:jar"
has "$WORK/g-app.log" "> Task :shop-core:jar"
hasnt "$WORK/g-app.log" "> Task :shop-common:test"
hasnt "$WORK/g-app.log" "> Task :shop-core:build"
# buildNeeded, buildDependents 는 Gradle 9 에서 사용 중단(deprecated) 경고가 나오지만 동작한다
run "$WORK/g-needed.log" "${GRADLE[@]}" :shop-app:buildNeeded
has "$WORK/g-needed.log" "> Task :shop-common:build"
has "$WORK/g-needed.log" "> Task :shop-core:build"
run "$WORK/g-clean2.log" "${GRADLE[@]}" clean
(cd shop-core && run "$WORK/g-sub.log" ../gradlew --no-daemon --console=plain build)
has "$WORK/g-sub.log" "> Task :shop-common:jar"
run "$WORK/g-dependents.log" "${GRADLE[@]}" :shop-common:buildDependents
has "$WORK/g-dependents.log" "> Task :shop-common:build"
has "$WORK/g-dependents.log" "> Task :shop-app:build"
has "$WORK/g-dependents.log" "> Task :shop-core:build"
run "$WORK/g-parallel.log" "${GRADLE[@]}" --parallel clean build
has "$WORK/g-parallel.log" "BUILD SUCCESSFUL"

# 3. 표준프레임워크 Boot Parent(선택) -------------------------------------------
if [ "${EGOV:-0}" = 1 ]; then
  step "shop-egov: Boot Parent 아래의 멀티 모듈 프로젝트"
  cd "$ROOT/shop-egov"
  run "$WORK/egov.log" "${MVN[@]}" clean package
  has "$WORK/egov.log" "BUILD SUCCESS"
  [ "$(java -Dstdout.encoding=UTF-8 -cp "$CP" shop.app.Main)" = "합계: 3500원" ] || fail "shop-egov 실행 결과가 글과 다르다"
  (cd shop-core && run "$WORK/egov-eff.log" ../mvnw -B -ntp "-Dmaven.repo.local=$REPO" help:effective-pom "-Doutput=$WORK/effective-pom.xml")
  has "$WORK/effective-pom.xml" "<egovframe.boot.starter.version>5.1.0</egovframe.boot.starter.version>"
fi

# 정리 ---------------------------------------------------------------------------
cd "$ROOT"
for d in shop shop-egov; do
  rm -rf "$d/target" "$d"/*/target "$d/build" "$d"/*/build "$d/.gradle" "$d/buildSrc/.gradle"
done
echo "08-multi-module: 모든 확인 통과"
