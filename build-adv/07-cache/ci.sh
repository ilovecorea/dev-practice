#!/bin/bash
# 심화 7편 빌드 캐시 실습의 검사 스크립트. 이 폴더에서 bash ci.sh 로 실행한다.
# 빌드 시간은 PC마다 다르므로 재지 않고, 캐시가 동작하는지만 확인한다.
#   1. gen.py 로 다시 만든 프로젝트가 bank/ 의 파일과 같은지
#   2. Maven 빌드 캐시 확장: 두 번째 빌드에서 모든 모듈을 캐시에서 복원하는지
#   3. Maven 빌드 캐시 확장: reconcile 설정이 -DskipTests 빌드 결과물의 재사용을 막는지,
#      설정 파일을 빼면 테스트하지 않은 결과물을 재사용하는지(글에서 재현한 문제)
#   4. Gradle 빌드 캐시: 두 번째 clean build 에서 컴파일과 테스트를 캐시에서 복원하는지
# mvnd 와 원격 캐시 서버는 검사하지 않는다.
set -euo pipefail
cd "$(dirname "$0")"
HERE=$PWD

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

fail() { echo "실패: $*" >&2; exit 1; }
# 로그 파일에서 문구가 나온 줄 수를 센다(없으면 0).
count() { grep -cF -- "$1" "$2" || true; }

echo "--- 1. gen.py 로 만든 프로젝트와 bank/ 비교"
python3 gen.py "$TMP/gen" > "$TMP/gen.log"
grep -qx 'ok 600 classes 120 test classes' "$TMP/gen.log" || fail "gen.py 출력: $(cat "$TMP/gen.log")"
diff -r -q -x build -x target -x .gradle -x .mvn -x gradle -x gradlew -x gradlew.bat -x mvnw -x mvnw.cmd \
  "$TMP/gen" bank || fail "gen.py 결과와 bank/ 가 다르다"

# Maven: 로컬 저장소와 빌드 캐시를 임시 폴더에 둔다. 사용자의 ~/.m2 에 설치하거나 캐시를 남기지 않는다.
# ~/.m2/repository 가 있으면 읽기 전용(tail)으로 붙여 다운로드를 줄인다.
MVN_OPTS=(-B -Dmaven.repo.local="$TMP/m2")
if [ -d "$HOME/.m2/repository" ]; then
  MVN_OPTS+=(-Dmaven.repo.local.tail="$HOME/.m2/repository")
fi
mvnw_in() { local dir=$1; shift; (cd "$dir" && ./mvnw "${MVN_OPTS[@]}" "$@"); }

echo "--- 2. Maven: -DskipTests 빌드 후 테스트하는 빌드(reconcile 설정 있음)"
mvnw_in bank clean install -DskipTests > "$TMP/m1.log" 2>&1 || { tail -40 "$TMP/m1.log"; fail "Maven -DskipTests 빌드"; }
mvnw_in bank clean install > "$TMP/m2.log" 2>&1 || { tail -40 "$TMP/m2.log"; fail "Maven 빌드"; }
[ "$(count 'Plugin parameter mismatch found. Parameter: skipTests, expected: true, actual: false' "$TMP/m2.log")" -ge 1 ] \
  || fail "reconcile 설정이 skipTests 차이를 찾지 못했다"
[ "$(count 'Tests run: 108, Failures: 0, Errors: 0, Skipped: 0' "$TMP/m2.log")" -eq 10 ] \
  || fail "두 번째 빌드에서 10개 모듈의 테스트(모듈마다 108건)가 모두 실행되지 않았다"

echo "--- 3. Maven: 같은 입력으로 다시 빌드하면 11개 모듈(부모 POM 포함)을 캐시에서 복원"
mvnw_in bank clean install > "$TMP/m3.log" 2>&1 || { tail -40 "$TMP/m3.log"; fail "Maven 캐시 빌드"; }
[ "$(count 'Found cached build, restoring com.example.bank:' "$TMP/m3.log")" -eq 11 ] || fail "캐시에서 복원한 모듈이 11개가 아니다"
[ "$(count 'Skipping plugin execution (cached): surefire:test' "$TMP/m3.log")" -eq 10 ] || fail "surefire:test 를 캐시로 건너뛰지 않았다"
[ "$(count 'Tests run:' "$TMP/m3.log")" -eq 0 ] || fail "캐시 빌드에서 테스트가 실행되었다"

echo "--- 4. Maven: 캐시 설정 파일을 빼면 테스트하지 않은 결과물을 재사용(글에서 재현한 문제)"
rsync -a --exclude target --exclude build --exclude .gradle bank/ "$TMP/nocfg/"
rm "$TMP/nocfg/.mvn/maven-build-cache-config.xml"
rm -rf "$TMP/build-cache"
mvnw_in "$TMP/nocfg" clean install -DskipTests > "$TMP/n1.log" 2>&1 || { tail -40 "$TMP/n1.log"; fail "설정 없는 -DskipTests 빌드"; }
mvnw_in "$TMP/nocfg" clean install > "$TMP/n2.log" 2>&1 || { tail -40 "$TMP/n2.log"; fail "설정 없는 빌드"; }
[ "$(count 'Skipping plugin execution (cached): surefire:test' "$TMP/n2.log")" -eq 10 ] || fail "설정이 없을 때 surefire:test 를 건너뛰지 않았다"
[ "$(count 'Tests run:' "$TMP/n2.log")" -eq 0 ] || fail "설정이 없을 때 테스트가 실행되었다"
grep -qF 'BUILD SUCCESS' "$TMP/n2.log" || fail "설정 없는 빌드가 BUILD SUCCESS 로 끝나지 않았다"

echo "--- 5. Gradle: 빌드 캐시를 켜고 clean build 를 두 번 실행"
# 로컬 빌드 캐시를 임시 폴더에 두는 init 스크립트. 이전에 남은 캐시와 상관없이 첫 빌드는 캐시가 비어 있다.
cat > "$TMP/local-cache.init.gradle" <<EOF
settingsEvaluated { settings ->
    settings.buildCache {
        local {
            directory = new File('$TMP/gradle-build-cache')
        }
    }
}
EOF
GRADLE=(./gradlew --no-daemon --console=plain --build-cache -I "$TMP/local-cache.init.gradle")
(cd bank && "${GRADLE[@]}" clean build) > "$TMP/g1.log" 2>&1 || { tail -40 "$TMP/g1.log"; fail "Gradle 첫 빌드"; }
grep -qF 'from cache' "$TMP/g1.log" && fail "첫 빌드에서 캐시를 사용했다(캐시가 비어 있어야 한다)"
tests=$(cat bank/*/build/test-results/test/*.xml | grep -o '<testcase ' | wc -l | tr -d ' ')
[ "$tests" -eq 1080 ] || fail "Gradle 테스트 수가 1080이 아니다: $tests"
(cd bank && "${GRADLE[@]}" clean build) > "$TMP/g2.log" 2>&1 || { tail -40 "$TMP/g2.log"; fail "Gradle 캐시 빌드"; }
grep -qxF '> Task :common:compileJava FROM-CACHE' "$TMP/g2.log" || fail "common:compileJava 가 캐시에서 복원되지 않았다"
grep -qxF '> Task :common:test FROM-CACHE' "$TMP/g2.log" || fail "common:test 가 캐시에서 복원되지 않았다"
grep -qF '57 actionable tasks: 20 executed, 30 from cache, 7 up-to-date' "$TMP/g2.log" \
  || fail "Gradle 캐시 빌드의 태스크 수: $(grep 'actionable tasks' "$TMP/g2.log")"

echo "모든 검사 통과"
