#!/bin/bash
# 1편 설치와 도구·JDK 조합 확인을 GitHub Actions(JDK 25)에서 다시 확인한다.
# Java 8, 11 처럼 CI 에 없는 JDK 가 필요한 조합은 README 에만 적었다.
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
#   expect_major <클래스 파일> <기대 값>
expect_major() {
  local major
  major=$(javap -v "$1" | awk '/major version/ {print $3}')
  [ "$major" = "$2" ] || { echo "클래스 파일 버전이 $major 다(기대 $2): $1"; exit 1; }
  echo "[ok] 클래스 파일 버전 $major: $1"
}

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# 1. hello/: Gradle 9.9.3 래퍼와 Maven 3.10.2 래퍼로 같은 소스를 빌드한다.
(cd hello && ./gradlew -q --no-daemon build)
expect_major hello/build/classes/java/main/demo/Hello.class 69
(cd hello && ./mvnw -B -q package)
expect_major hello/target/classes/demo/Hello.class 69

# 2. Groovy 빌드 파일은 Gradle 8.14.8 을 Java 25 로 실행해도 빌드된다.
#    hello/ 를 임시 폴더에 복사하고 래퍼 버전만 8.14.8 로 바꿔 실행한다.
cp -R hello "$TMP/hello-8"
rm -rf "$TMP/hello-8/build" "$TMP/hello-8/target"
sed -i.bak 's/gradle-9\.9\.3-bin/gradle-8.14.8-bin/' "$TMP/hello-8/gradle/wrapper/gradle-wrapper.properties"
(cd "$TMP/hello-8" && ./gradlew -q --no-daemon build)
expect_major "$TMP/hello-8/build/classes/java/main/demo/Hello.class" 69

# 3. Kotlin 빌드 파일은 Gradle 8.14.8 을 Java 25 로 실행하면 실패한다.
#    오류 내용에는 Java 버전 문자열(25.x)만 나온다.
expect_fail "Gradle 8.14.8 + Java 25 + Kotlin 빌드 파일" "What went wrong:" \
  bash -c 'cd hello-kts && ./gradlew --no-daemon build'
out=$(cd hello-kts && ./gradlew --no-daemon build 2>&1 || true)
grep -A1 "What went wrong:" <<<"$out" | tail -1 | grep -qE '^25(\.|$)' \
  || { echo "오류 내용이 Java 버전 문자열이 아니다"; echo "$out" | tail -20; exit 1; }
echo "[ok] 오류 내용이 Java 버전 문자열이다"

# 4. 중복 의존성 선언: Maven 3.10.2 는 실패한다.
expect_fail "Maven 3.10.2 중복 의존성" "must be unique: org.slf4j:slf4j-api:jar -> duplicate declaration of version 2.0.17 @ line 12, column 17" \
  bash -c 'cd dup-dependency && ./mvnw -B validate'
# 검사를 끄는 옵션을 붙여도 결과는 같다.
expect_fail "Maven 3.10.2 + -Dmaven.resolver.validation=off" "must be unique" \
  bash -c 'cd dup-dependency && ./mvnw -B validate -Dmaven.resolver.validation=off'

# 5. 같은 POM 을 Maven 3.9.16 으로 검사하면 경고만 내고 성공한다.
cp -R dup-dependency "$TMP/dup-39"
sed -i.bak 's/3\.10\.2/3.9.16/g' "$TMP/dup-39/.mvn/wrapper/maven-wrapper.properties"
out=$(cd "$TMP/dup-39" && ./mvnw -B validate 2>&1)
grep -q "\[WARNING\] 'dependencies.dependency.(groupId:artifactId:type:classifier)' must be unique" <<<"$out" \
  && grep -q "BUILD SUCCESS" <<<"$out" \
  || { echo "Maven 3.9.16 결과가 다르다"; echo "$out" | tail -20; exit 1; }
echo "[ok] Maven 3.9.16 은 경고 후 성공"

echo "01-install 통과"
