#!/bin/bash
# 심화 8편 빌드 도구 전환 실습의 검사 스크립트. 이 폴더에서 bash ci.sh 로 실행한다.
#   1. Maven 프로젝트(shop) 빌드
#   2. gradle init 으로 임시 폴더에서 다시 변환하고, 변환 결과가 글과 shop-gradle 과 맞는지 확인
#   3. 고치지 않은 변환 결과는 테스트를 찾지 못해 실패하는지 확인(실패하는 것이 정상)
#   4. 고친 Gradle 빌드(shop-gradle) 빌드와 결과물 비교(compare.sh)
#   5. 의존성 목록, Gradle 이 만든 POM, prod 값 빌드 확인
#   6. 서블릿 API 를 runtime 범위로 바꾸면 Maven 컴파일이 실패하는지 확인(실패하는 것이 정상)
set -euo pipefail
cd "$(dirname "$0")"
HERE=$PWD

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

fail() { echo "실패: $*" >&2; exit 1; }
has() { grep -qF -- "$1" "$2" || fail "$2 에 '$1' 이 없다"; }

# Maven 로컬 저장소는 임시 폴더에 둔다. 사용자의 ~/.m2 에 shop 모듈을 설치하지 않는다.
# ~/.m2/repository 가 있으면 읽기 전용(tail)으로 붙여 다운로드를 줄인다.
MVN_OPTS=(-B -Dmaven.repo.local="$TMP/m2")
if [ -d "$HOME/.m2/repository" ]; then
  MVN_OPTS+=(-Dmaven.repo.local.tail="$HOME/.m2/repository")
fi
mvnw_in() { local dir=$1; shift; (cd "$dir" && "$HERE/shop/mvnw" "${MVN_OPTS[@]}" "$@"); }
gradlew_in() { local dir=$1; shift; "$HERE/shop-gradle/gradlew" -p "$dir" --no-daemon --console=plain "$@"; }

echo "--- 1. Maven 빌드(shop)"
mvnw_in shop clean install > "$TMP/m.log" 2>&1 || { tail -40 "$TMP/m.log"; fail "Maven 빌드"; }
[ -f shop/shop-core/target/shop-core-1.0.0.jar ] || fail "shop-core JAR 가 없다"
[ -f shop/shop-web/target/shop-web-1.0.0.war ] || fail "shop-web WAR 가 없다"
has 'Tests run: 2, Failures: 0, Errors: 0, Skipped: 0' "$TMP/m.log"

echo "--- 2. gradle init 으로 다시 변환"
rsync -a --exclude target --exclude .mvn --exclude mvnw --exclude mvnw.cmd shop/ "$TMP/conv/"
gradlew_in "$TMP/conv" init --type pom --dsl groovy --overwrite > "$TMP/init.log" 2>&1 || { cat "$TMP/init.log"; fail "gradle init"; }
has 'Maven to Gradle conversion is an incubating feature.' "$TMP/init.log"
# gradle init 이 만든 파일 목록(글의 목록과 같아야 한다)
(cd "$TMP/conv" && find . -type f -not -path './.gradle/*' -not -path './buildSrc/.gradle/*' -not -name pom.xml -not -path './shop-*/src/*' | sed 's#^\./##' | LC_ALL=C sort) > "$TMP/files.txt"
cat > "$TMP/files-expected.txt" <<'EOF'
buildSrc/build.gradle
buildSrc/src/main/groovy/buildlogic.java-conventions.gradle
gradle.properties
gradle/libs.versions.toml
gradle/wrapper/gradle-wrapper.jar
gradle/wrapper/gradle-wrapper.properties
gradlew
gradlew.bat
settings.gradle
shop-core/build.gradle
shop-web/build.gradle
EOF
diff "$TMP/files-expected.txt" "$TMP/files.txt" || fail "gradle init 이 만든 파일 목록이 글과 다르다"
conv=$TMP/conv/buildSrc/src/main/groovy/buildlogic.java-conventions.gradle
has 'mavenLocal()' "$conv"
has "testImplementation 'org.junit.jupiter:junit-jupiter:6.1.3'" "$conv"
has 'java.sourceCompatibility = JavaVersion.VERSION_1_8' "$conv"
has '// TODO: This exclude was sourced from a POM exclusion and is NOT exactly equivalent' "$TMP/conv/shop-core/build.gradle"
has "providedCompile libs.jakarta.servlet.jakarta.servlet.api" "$TMP/conv/shop-web/build.gradle"
has "id 'war'" "$TMP/conv/shop-web/build.gradle"
has 'org.gradle.configuration-cache=true' "$TMP/conv/gradle.properties"
# 고치지 않은 파일은 주석과 빈 줄을 빼면 shop-gradle 의 파일과 같아야 한다.
strip() { grep -vE '^[[:space:]]*(//|#|/\*|\*)' "$1" | grep -v '^[[:space:]]*$'; }
for f in settings.gradle shop-web/build.gradle buildSrc/build.gradle gradle.properties gradle/libs.versions.toml gradle/wrapper/gradle-wrapper.properties; do
  diff <(strip "$TMP/conv/$f") <(strip "shop-gradle/$f") || fail "$f 가 gradle init 결과와 다르다"
done

echo "--- 3. 고치지 않은 변환 결과로 빌드(실패하는 것이 정상)"
# 변환한 빌드는 저장소 목록 맨 앞에 mavenLocal() 을 둔다. 그래서 실패하는 단계가 Maven 로컬 저장소의 내용에 따라 다르다.
# 3-1. 로컬 저장소가 비어 있으면(새 PC, CI) Maven Central 의 Gradle 모듈 정보(.module)를 읽고,
#      sourceCompatibility 1.8 과 JUnit 6(Java 17 이상)이 맞지 않아 의존성 해석에서 실패한다.
if gradlew_in "$TMP/conv" build -Dmaven.repo.local="$TMP/m2-empty" > "$TMP/conv-build-empty.log" 2>&1; then
  fail "고치지 않은 변환 결과의 빌드가 성공했다(빈 로컬 저장소)"
fi
has "is only compatible with JVM runtime version 17 or newer" "$TMP/conv-build-empty.log"
# 3-2. Maven 으로 한 번 빌드해 JUnit 이 로컬 저장소에 있으면(.module 파일 없음) 의존성 해석은 통과하고,
#      useJUnitPlatform() 이 없어 테스트를 찾지 못해 실패한다. 글의 실습 결과는 이 경우다.
(cd shop && "$HERE/shop/mvnw" -B -q -Dmaven.repo.local="$TMP/m2-full" test-compile) > "$TMP/m-full.log" 2>&1 || { tail -40 "$TMP/m-full.log"; fail "Maven test-compile"; }
if gradlew_in "$TMP/conv" build -Dmaven.repo.local="$TMP/m2-full" > "$TMP/conv-build.log" 2>&1; then
  fail "고치지 않은 변환 결과의 빌드가 성공했다(Maven 로컬 저장소)"
fi
has "Execution failed for task ':shop-core:test'." "$TMP/conv-build.log"
has 'There are test sources present and no filters are applied, but the test task did not discover any tests to execute.' "$TMP/conv-build.log"
has 'warning: [options] source value 8 is obsolete and will be removed in a future release' "$TMP/conv-build.log"

echo "--- 4. 고친 Gradle 빌드(shop-gradle)와 결과물 비교"
gradlew_in shop-gradle clean build > "$TMP/g.log" 2>&1 || { tail -40 "$TMP/g.log"; fail "Gradle 빌드"; }
[ "$(unzip -p shop-gradle/shop-core/build/libs/shop-core-1.0.0.jar app.properties)" = $'app.version=1.0.0\napp.env=local' ] \
  || fail "Gradle JAR 의 app.properties 가 글과 다르다"
bash compare.sh shop shop-gradle > "$TMP/compare.log" 2>&1 || { cat "$TMP/compare.log"; fail "결과물 비교"; }
cat "$TMP/compare.log"
# WAR 파일 목록의 차이는 글과 같이 Maven 의 pom 파일 두 개뿐이어야 한다.
has '< META-INF/maven/com.example.shop/shop-web/pom.properties' "$TMP/compare.log"
has '< META-INF/maven/com.example.shop/shop-web/pom.xml' "$TMP/compare.log"
[ "$(grep -c 'cafebabe00000041' "$TMP/compare.log")" -eq 4 ] || fail "클래스 파일 주 버전이 65(Java 21)가 아니다"
# unzip -l 의 날짜 형식은 macOS(MM-DD-YYYY)와 Ubuntu(YYYY-MM-DD)가 다르므로 둘 다 받는다.
grep -qE 'maven : (12-01-2026|2026-12-01) 00:00' "$TMP/compare.log" || fail "Maven 결과물의 파일 시각이 2026-12-01 00:00 이 아니다"
grep -qE 'gradle: (02-01-1980|1980-02-01) 00:00' "$TMP/compare.log" || fail "Gradle 결과물의 파일 시각이 1980-02-01 00:00 이 아니다"

echo "--- 5. 의존성 목록, 생성한 POM, prod 값"
mvnw_in shop dependency:tree -pl shop-core > "$TMP/tree.log" 2>&1 || { tail -40 "$TMP/tree.log"; fail "dependency:tree"; }
has '+- org.apache.commons:commons-text:jar:1.15.0:compile' "$TMP/tree.log"
has '+- org.apache.commons:commons-lang3:jar:3.20.0:compile' "$TMP/tree.log"
gradlew_in shop-gradle -q :shop-core:dependencies --configuration runtimeClasspath > "$TMP/gdeps.log" 2>&1 || { cat "$TMP/gdeps.log"; fail "Gradle dependencies"; }
has '+--- org.apache.commons:commons-text:1.15.0' "$TMP/gdeps.log"
has '\--- org.apache.commons:commons-lang3:3.20.0' "$TMP/gdeps.log"
gradlew_in shop-gradle -q generatePomFileForMavenPublication > "$TMP/pom.log" 2>&1 || { cat "$TMP/pom.log"; fail "POM 생성"; }
webpom=shop-gradle/shop-web/build/publications/maven/pom-default.xml
grep -A3 '<artifactId>jakarta.servlet-api</artifactId>' "$webpom" | grep -qF '<scope>runtime</scope>' \
  || fail "생성된 POM 에서 서블릿 API 가 runtime 범위가 아니다"
grep -qF '<packaging>' "$webpom" && fail "생성된 POM 에 packaging 이 있다"
has '<exclusions>' shop-gradle/shop-core/build/publications/maven/pom-default.xml
# prod 값으로 빌드한다. env 테스트는 local 값을 기대하므로 테스트를 건너뛴다.
mvnw_in shop clean package -Pprod -DskipTests > "$TMP/mprod.log" 2>&1 || { tail -40 "$TMP/mprod.log"; fail "Maven -Pprod"; }
unzip -p shop/shop-core/target/shop-core-1.0.0.jar app.properties | grep -qx 'app.env=prod' || fail "Maven -Pprod 결과가 prod 가 아니다"
gradlew_in shop-gradle clean build -Papp.env=prod -x test > "$TMP/gprod.log" 2>&1 || { tail -40 "$TMP/gprod.log"; fail "Gradle -Papp.env=prod"; }
unzip -p shop-gradle/shop-core/build/libs/shop-core-1.0.0.jar app.properties | grep -qx 'app.env=prod' || fail "Gradle -Papp.env=prod 결과가 prod 가 아니다"
# 테스트까지 실행하면 env 테스트가 local 값을 기대하므로 실패한다(실패하는 것이 정상).
if mvnw_in shop clean package -Pprod > "$TMP/mprod2.log" 2>&1; then fail "-Pprod 빌드의 테스트가 통과했다"; fi
has 'expected: <local/1.0.0> but was: <prod/1.0.0>' "$TMP/mprod2.log"

echo "--- 6. 서블릿 API 를 runtime 범위로 바꾼 Maven 빌드(실패하는 것이 정상)"
rsync -a --exclude target shop/ "$TMP/rt/"
sed -i.bak 's#<scope>provided</scope>#<scope>runtime</scope>#' "$TMP/rt/shop-web/pom.xml"
if mvnw_in "$TMP/rt" clean package -DskipTests > "$TMP/rt.log" 2>&1; then fail "runtime 범위로 바꾼 빌드가 성공했다"; fi
has 'COMPILATION ERROR' "$TMP/rt.log"
has 'PriceServlet.java:[4,34] package jakarta.servlet.annotation does not exist' "$TMP/rt.log"

echo "모든 검사 통과"
