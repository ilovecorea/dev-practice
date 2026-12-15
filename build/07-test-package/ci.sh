#!/bin/bash
# 7편 테스트와 패키징 실습을 Maven 과 Gradle 로 실행하고, 글에 실린 결과가 나오는지 확인한다.
#   bash ci.sh          표준프레임워크 저장소가 필요 없는 단계만 실행한다
#   EGOV=1 bash ci.sh   egov-boot(표준프레임워크 Boot Parent)도 함께 빌드한다
#
# 로컬 Maven 저장소는 기본으로 임시 폴더를 쓴다. 실습 라이브러리(demo:greet-*)를 ~/.m2 에 설치하지 않으려는 것이다.
# Gradle 의 mavenLocal() 도 -Dmaven.repo.local 을 따르므로 같은 임시 저장소에서 라이브러리를 찾는다.
# 내 ~/.m2/repository 를 쓰려면 M2_REPO=$HOME/.m2/repository bash ci.sh 로 실행한다.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
REPO=${M2_REPO:-$WORK/m2}

MVN=(./mvnw -B -ntp "-Dmaven.repo.local=$REPO")
GRADLE=(./gradlew --no-daemon --console=plain "-Dmaven.repo.local=$REPO")
# 리눅스의 POSIX 로캘에서도 한글 출력이 깨지지 않게 표준 출력 인코딩을 UTF-8 로 지정한다
JAVA_JAR=(java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar)

fail() { echo "실패: $*" >&2; exit 1; }
# 파일에 문구가 들어 있는지 확인한다
has() { grep -qF -- "$2" "$1" || { echo "--- $1"; cat "$1"; fail "'$2' 가 출력에 없다"; }; }
# 파일에 문구가 없는지 확인한다
hasnt() { if grep -qF -- "$2" "$1"; then echo "--- $1"; cat "$1"; fail "'$2' 가 출력에 있다"; fi; }
# 명령이 실패(0 이 아닌 종료 코드)하는지 확인한다. 출력은 첫 인자 파일에 남긴다
must_fail() { local out=$1; shift; if "$@" >"$out" 2>&1; then cat "$out"; fail "성공하면 안 되는 명령이 성공했다: $*"; fi; }
# 명령을 실행하고 출력을 파일에 남긴다. 실패하면 출력을 보여 주고 끝낸다
run() { local out=$1; shift; "$@" >"$out" 2>&1 || { cat "$out"; fail "$*"; }; }

step() { echo "--- $*"; }

# 1. 실습 라이브러리 설치 -----------------------------------------------------
step "greet-libs: Maven 으로 설치, Gradle 로 빌드와 발행"
cd "$ROOT/greet-libs"
run "$WORK/libs-mvn.log" "${MVN[@]}" clean install
[ -f "$REPO/demo/greet-ko/1.0/greet-ko-1.0.jar" ] || fail "greet-ko 가 설치되지 않았다"
# Gradle 설정은 다른 임시 저장소에 발행해, Maven 으로 설치한 라이브러리를 덮어쓰지 않는다
run "$WORK/libs-gradle.log" ./gradlew --no-daemon --console=plain "-Dmaven.repo.local=$WORK/m2-gradle" clean build publishToMavenLocal
[ -f "$WORK/m2-gradle/demo/greet-en/1.0/greet-en-1.0.jar" ] || fail "Gradle 로 greet-en 을 발행하지 못했다"
unzip -p greet-ko/build/libs/greet-ko-1.0.jar META-INF/services/greet.Greeter | grep -qx greet.ko.KoGreeter

# 2. 테스트 실행 ----------------------------------------------------------------
step "hello-app: 테스트 실행"
cd "$ROOT/hello-app"
run "$WORK/app-test-mvn.log" "${MVN[@]}" clean test
has "$WORK/app-test-mvn.log" "Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider"
has "$WORK/app-test-mvn.log" "Tests run: 2, Failures: 0, Errors: 0, Skipped: 0"
[ -f target/surefire-reports/TEST-app.CalculatorTest.xml ] && [ -f target/surefire-reports/app.CalculatorTest.txt ] || fail "surefire 결과 파일이 없다"
run "$WORK/app-test-gradle.log" "${GRADLE[@]}" clean test
[ -f build/test-results/test/TEST-app.CalculatorTest.xml ] && [ -f build/reports/tests/test/index.html ] || fail "Gradle 테스트 결과 파일이 없다"

step "hello-app: 테스트 건너뛰기"
run "$WORK/skip1.log" "${MVN[@]}" clean package -DskipTests
has "$WORK/skip1.log" "Tests are skipped."
[ -d target/test-classes ] || fail "-DskipTests 인데 target/test-classes 가 없다"
run "$WORK/skip2.log" "${MVN[@]}" clean package -Dmaven.test.skip=true
has "$WORK/skip2.log" "Not compiling test sources"
[ ! -d target/test-classes ] || fail "-Dmaven.test.skip=true 인데 target/test-classes 가 있다"
run "$WORK/skip3.log" "${GRADLE[@]}" clean build -x test
hasnt "$WORK/skip3.log" "> Task :test"
hasnt "$WORK/skip3.log" "> Task :compileTestJava"
has "$WORK/skip3.log" "> Task :check"

step "hello-app: 테스트 하나만 실행"
run "$WORK/one-mvn.log" "${MVN[@]}" test -Dtest='CalculatorTest#add'
has "$WORK/one-mvn.log" "Tests run: 1, Failures: 0, Errors: 0, Skipped: 0"
run "$WORK/one-gradle.log" "${GRADLE[@]}" test --tests 'app.CalculatorTest.add'
grep -q 'tests="1"' build/test-results/test/TEST-app.CalculatorTest.xml || fail "Gradle 에서 테스트 하나만 실행되지 않았다"

step "hello-app: 메인 클래스가 없는 JAR 파일은 실행되지 않는다(실패하는 것이 정상)"
run "$WORK/nomain-build.log" "${MVN[@]}" clean package -DskipTests
must_fail "$WORK/nomain-run.log" "${JAVA_JAR[@]}" target/hello-app-1.0.jar
grep -qE "no main manifest attribute|기본 Manifest 속성이 없습니다" "$WORK/nomain-run.log" || { cat "$WORK/nomain-run.log"; fail "매니페스트 오류 문구가 다르다"; }

step "hello-app: 테스트를 일부러 실패시킨다(실패하는 것이 정상)"
# 작업 폴더를 복사해 assertEquals(3, …) 를 assertEquals(4, …) 로 바꾼다. 원본 소스는 건드리지 않는다
cp -R "$ROOT/hello-app" "$WORK/fail-app"
cd "$WORK/fail-app"
rm -rf build target .gradle
sed 's/assertEquals(3, /assertEquals(4, /' src/test/java/app/CalculatorTest.java > "$WORK/CalculatorTest.java"
mv "$WORK/CalculatorTest.java" src/test/java/app/CalculatorTest.java
must_fail "$WORK/fail-mvn.log" "${MVN[@]}" package
has "$WORK/fail-mvn.log" "CalculatorTest.add:11 expected: <4> but was: <3>"
has "$WORK/fail-mvn.log" "Tests run: 2, Failures: 1, Errors: 0, Skipped: 0"
[ ! -f target/hello-app-1.0.jar ] || fail "Maven 은 테스트가 실패하면 JAR 파일을 만들지 않아야 한다"
must_fail "$WORK/fail-gradle.log" "${GRADLE[@]}" build
has "$WORK/fail-gradle.log" "> Task :test FAILED"
has "$WORK/fail-gradle.log" "org.opentest4j.AssertionFailedError at CalculatorTest.java:11"
has "$WORK/fail-gradle.log" "2 tests completed, 1 failed"
# Gradle 은 jar 태스크를 test 태스크보다 먼저 실행해, 빌드가 실패해도 JAR 파일이 남는다
jar_line=$(grep -n '^> Task :jar' "$WORK/fail-gradle.log" | cut -d: -f1)
test_line=$(grep -n '^> Task :test FAILED' "$WORK/fail-gradle.log" | cut -d: -f1)
[ -n "$jar_line" ] && [ "$jar_line" -lt "$test_line" ] || fail ":jar 가 :test 보다 먼저 실행되지 않았다"
[ -f build/libs/hello-app-1.0.jar ] || fail "Gradle 빌드가 실패한 뒤 JAR 파일이 남아 있지 않다"

# 3. 메인 클래스 지정 -----------------------------------------------------------
step "hello-app-main: 메인 클래스는 있지만 의존성이 없다(실패하는 것이 정상)"
cd "$ROOT/hello-app-main"
run "$WORK/main-mvn.log" "${MVN[@]}" clean package -DskipTests
unzip -p target/hello-app-1.0.jar META-INF/MANIFEST.MF > "$WORK/main-manifest.txt"
has "$WORK/main-manifest.txt" "Main-Class: app.Main"
has "$WORK/main-manifest.txt" "Created-By: Maven JAR Plugin 3.5.1"
must_fail "$WORK/main-run-mvn.log" "${JAVA_JAR[@]}" target/hello-app-1.0.jar
has "$WORK/main-run-mvn.log" "java.lang.NoClassDefFoundError: greet/Greeter"
has "$WORK/main-run-mvn.log" "at app.Main.main(Main.java:8)"
run "$WORK/main-gradle.log" "${GRADLE[@]}" clean jar
must_fail "$WORK/main-run-gradle.log" "${JAVA_JAR[@]}" build/libs/hello-app-1.0.jar
has "$WORK/main-run-gradle.log" "java.lang.NoClassDefFoundError: greet/Greeter"

# 4. 의존성 포함 JAR 파일 -------------------------------------------------------
step "hello-app-shade: 서비스 파일 하나가 사라진다"
cd "$ROOT/hello-app-shade"
run "$WORK/shade-mvn.log" "${MVN[@]}" clean package -DskipTests
has "$WORK/shade-mvn.log" "greet-en-1.0.jar, greet-ko-1.0.jar define 1 overlapping resource:"
has "$WORK/shade-mvn.log" "  - META-INF/services/greet.Greeter"
[ -f target/original-hello-app-1.0.jar ] || fail "original-hello-app-1.0.jar 가 없다"
"${JAVA_JAR[@]}" target/hello-app-1.0.jar > "$WORK/shade-run.txt"
printf '안녕하세요, 빌드\n1 + 2 = 3\n' | diff - "$WORK/shade-run.txt"
[ "$(unzip -p target/hello-app-1.0.jar META-INF/services/greet.Greeter)" = "greet.ko.KoGreeter" ] || fail "shade 서비스 파일이 글과 다르다"
run "$WORK/shadow.log" "${GRADLE[@]}" clean shadowJar
hasnt "$WORK/shadow.log" "overlapping"
"${JAVA_JAR[@]}" build/libs/hello-app-1.0-all.jar > "$WORK/shadow-run.txt"
printf '안녕하세요, 빌드\n1 + 2 = 3\n' | diff - "$WORK/shadow-run.txt"
[ "$(unzip -p build/libs/hello-app-1.0-all.jar META-INF/services/greet.Greeter)" = "greet.ko.KoGreeter" ] || fail "Shadow 서비스 파일이 글과 다르다"

step "hello-app-shade-merged: 서비스 파일을 합친다"
cd "$ROOT/hello-app-shade-merged"
run "$WORK/merged-mvn.log" "${MVN[@]}" clean package -DskipTests
hasnt "$WORK/merged-mvn.log" "  - META-INF/services/greet.Greeter"
has "$WORK/merged-mvn.log" "  - META-INF/MANIFEST.MF"
"${JAVA_JAR[@]}" target/hello-app-1.0.jar > "$WORK/merged-run.txt"
printf '안녕하세요, 빌드\nHello, 빌드\n1 + 2 = 3\n' | diff - "$WORK/merged-run.txt"
unzip -p target/hello-app-1.0.jar META-INF/services/greet.Greeter > "$WORK/merged-svc.txt"
has "$WORK/merged-svc.txt" "greet.ko.KoGreeter"
has "$WORK/merged-svc.txt" "greet.en.EnGreeter"
run "$WORK/merged-gradle.log" "${GRADLE[@]}" clean shadowJar
"${JAVA_JAR[@]}" build/libs/hello-app-1.0-all.jar > "$WORK/merged-run-gradle.txt"
printf '안녕하세요, 빌드\nHello, 빌드\n1 + 2 = 3\n' | diff - "$WORK/merged-run-gradle.txt"
[ "$(unzip -l build/libs/hello-app-1.0-all.jar | grep -c 'META-INF/services/greet.Greeter')" = 1 ] || fail "서비스 파일이 중복으로 들어갔다"

step "hello-app-shade-merged: duplicatesStrategy 없이 mergeServiceFiles() 만 쓰면 한 줄만 남는다"
cp -R "$ROOT/hello-app-shade-merged" "$WORK/merge-only"
cd "$WORK/merge-only"
rm -rf build target .gradle dependency-reduced-pom.xml
grep -v 'duplicatesStrategy = ' build.gradle > "$WORK/build.gradle" && mv "$WORK/build.gradle" build.gradle
run "$WORK/merge-only.log" "${GRADLE[@]}" shadowJar
[ "$(unzip -p build/libs/hello-app-1.0-all.jar META-INF/services/greet.Greeter)" = "greet.ko.KoGreeter" ] || fail "mergeServiceFiles() 만으로 결과가 글과 다르다"

# 5. Spring Boot 실행 JAR 파일 --------------------------------------------------
step "hello-boot: Maven repackage"
cd "$ROOT/hello-boot"
run "$WORK/boot-mvn.log" "${MVN[@]}" clean package
has "$WORK/boot-mvn.log" "spring-boot:4.2.0:repackage (repackage) @ hello-boot"
has "$WORK/boot-mvn.log" "with repackaged archive, adding nested dependencies in BOOT-INF/."
[ -f target/hello-boot-1.0.jar.original ] || fail "hello-boot-1.0.jar.original 이 없다"
"${JAVA_JAR[@]}" target/hello-boot-1.0.jar > "$WORK/boot-run-mvn.txt"
has "$WORK/boot-run-mvn.txt" "Started HelloApplication"
has "$WORK/boot-run-mvn.txt" "안녕하세요, 부트"
has "$WORK/boot-run-mvn.txt" "Hello, 부트"
unzip -p target/hello-boot-1.0.jar META-INF/MANIFEST.MF > "$WORK/boot-manifest.txt"
has "$WORK/boot-manifest.txt" "Main-Class: org.springframework.boot.loader.launch.JarLauncher"
has "$WORK/boot-manifest.txt" "Start-Class: app.HelloApplication"
has "$WORK/boot-manifest.txt" "Spring-Boot-Version: 4.2.0"
[ "$(unzip -l target/hello-boot-1.0.jar | grep -c 'BOOT-INF/lib/.*\.jar$')" = 23 ] || fail "BOOT-INF/lib 의 JAR 파일이 23개가 아니다"

step "hello-boot: Gradle bootJar"
run "$WORK/boot-gradle.log" "${GRADLE[@]}" clean build
has "$WORK/boot-gradle.log" "> Task :bootJar"
[ -f build/libs/hello-boot-1.0.jar ] && [ -f build/libs/hello-boot-1.0-plain.jar ] || fail "bootJar 결과 파일이 글과 다르다"
"${JAVA_JAR[@]}" build/libs/hello-boot-1.0.jar > "$WORK/boot-run-gradle.txt"
has "$WORK/boot-run-gradle.txt" "안녕하세요, 부트"
has "$WORK/boot-run-gradle.txt" "Hello, 부트"
[ "$(unzip -l build/libs/hello-boot-1.0.jar | grep -c 'BOOT-INF/lib/.*\.jar$')" = 23 ] || fail "BOOT-INF/lib 의 JAR 파일이 23개가 아니다"
# -plain.jar 는 일반 JAR 파일이라 java -jar 로 실행되지 않는다(실패하는 것이 정상)
must_fail "$WORK/plain-run.log" "${JAVA_JAR[@]}" build/libs/hello-boot-1.0-plain.jar

# 6. 표준프레임워크 Boot Parent(선택) -------------------------------------------
if [ "${EGOV:-0}" = 1 ]; then
  step "egov-boot: Boot Parent 5.1.0 으로 실행 JAR 파일 만들기"
  cd "$ROOT/egov-boot"
  run "$WORK/egov.log" "${MVN[@]}" clean package
  has "$WORK/egov.log" "spring-boot:3.5.16:repackage (repackage) @ egov-boot"
  "${JAVA_JAR[@]}" target/egov-boot-1.0.jar > "$WORK/egov-run.txt"
  has "$WORK/egov-run.txt" "Spring Boot 3.5.16"
fi

# 정리: 이 스크립트가 만든 결과물을 지운다 ---------------------------------------
cd "$ROOT"
for d in greet-libs hello-app hello-app-main hello-app-shade hello-app-shade-merged hello-boot egov-boot; do
  rm -rf "$d/target" "$d/build" "$d/.gradle" "$d/dependency-reduced-pom.xml" "$d"/greet-*/target "$d"/greet-*/build
done
echo "07-test-package: 모든 확인 통과"
