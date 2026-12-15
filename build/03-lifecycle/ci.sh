#!/bin/bash
# 3편(생명주기와 태스크) 실습 검사.
# hello 프로젝트를 Maven 래퍼와 Gradle 래퍼로 빌드하고, 글에 실린 출력의 중요한 줄이 나오는지 확인한다.
# 마지막에는 임시 폴더에 복사한 프로젝트에서 greet 의 반환값을 바꿔, Gradle의 컴파일 회피와
# 테스트 실패(일부러 실패시키는 예)를 확인한다.
set -euo pipefail
cd "$(dirname "$0")/hello"

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# 출력에 기대한 줄이 있는지 확인한다. 없으면 출력 전체를 보여 주고 실패한다.
expect() {
  local out=$1 pattern=$2
  if ! grep -qE -- "$pattern" "$out"; then
    echo "기대한 출력이 없다: $pattern" >&2
    cat "$out" >&2
    exit 1
  fi
}
# 출력에 나오면 안 되는 줄이 있으면 실패한다.
reject() {
  local out=$1 pattern=$2
  if grep -qE -- "$pattern" "$out"; then
    echo "나오면 안 되는 출력이 있다: $pattern" >&2
    cat "$out" >&2
    exit 1
  fi
}

echo "--- Maven: 생명주기 단계와 연결된 골"
./mvnw -B -ntp help:describe -Dcmd=package > "$tmp/describe.txt"
expect "$tmp/describe.txt" '^\* compile: org.apache.maven.plugins:maven-compiler-plugin:3.16.0:compile'
expect "$tmp/describe.txt" '^\* test: org.apache.maven.plugins:maven-surefire-plugin:3.6.1:test'
expect "$tmp/describe.txt" '^\* package: org.apache.maven.plugins:maven-jar-plugin:3.5.1:jar'

echo "--- Maven: package (플러그인 버전을 적지 않은 pom.xml)"
./mvnw -B -ntp clean package > "$tmp/package.txt"
expect "$tmp/package.txt" 'resources:3.5.0:resources'
expect "$tmp/package.txt" 'surefire:3.6.1:test'
expect "$tmp/package.txt" 'Tests run: 1, Failures: 0'
test -f target/hello-1.0.jar

echo "--- Maven: 다시 package 하면 컴파일은 건너뛰고 테스트는 다시 실행한다"
./mvnw -B -ntp package > "$tmp/repackage.txt"
expect "$tmp/repackage.txt" 'Nothing to compile - all classes are up to date'
expect "$tmp/repackage.txt" 'Tests run: 1, Failures: 0'

echo "--- Maven: pluginManagement 로 버전을 고정한 pom-pinned.xml"
./mvnw -B -ntp -f pom-pinned.xml clean package > "$tmp/pinned.txt"
expect "$tmp/pinned.txt" 'compiler:3.16.0:compile'
expect "$tmp/pinned.txt" 'jar:3.5.1:jar'

echo "--- Gradle: build"
./gradlew --no-daemon clean build --console=plain > "$tmp/gbuild.txt" 2>&1
expect "$tmp/gbuild.txt" '> Task :test$'
expect "$tmp/gbuild.txt" '> Task :processTestResources NO-SOURCE'
test -f build/libs/hello-1.0.jar

echo "--- Gradle: 태스크 의존 관계(--task-graph)"
./gradlew --no-daemon build --task-graph > "$tmp/graph.txt" 2>&1
expect "$tmp/graph.txt" '\\--- :build \(org.gradle.api.DefaultTask\)'
expect "$tmp/graph.txt" ':test \(org.gradle.api.tasks.testing.Test\)'

echo "--- Gradle: 바뀐 파일 없이 다시 build 하면 모든 태스크를 건너뛴다"
./gradlew --no-daemon build --console=plain > "$tmp/gbuild2.txt" 2>&1
expect "$tmp/gbuild2.txt" '> Task :test UP-TO-DATE'
expect "$tmp/gbuild2.txt" '5 actionable tasks: 5 up-to-date'

echo "--- Gradle: clean jar 는 테스트를 실행하지 않는다"
./gradlew --no-daemon clean jar --console=plain > "$tmp/jar.txt" 2>&1
expect "$tmp/jar.txt" '> Task :jar$'
reject "$tmp/jar.txt" '> Task :test'

echo "--- Gradle: publishToMavenLocal (임시 로컬 저장소에 설치)"
./gradlew --no-daemon publishToMavenLocal --console=plain -Dmaven.repo.local="$tmp/m2" > "$tmp/publish.txt" 2>&1
reject "$tmp/publish.txt" '> Task :test'
test -f "$tmp/m2/demo/hello/1.0/hello-1.0.jar"
test -f "$tmp/m2/demo/hello/1.0/hello-1.0.pom"
test -f "$tmp/m2/demo/hello/1.0/hello-1.0.module"

echo "--- Gradle: 메서드 본문만 바꾸면 테스트 소스는 다시 컴파일하지 않고, 테스트는 실패한다(실패가 정상)"
mkdir "$tmp/copy"
cp -R src build.gradle settings.gradle gradlew gradle "$tmp/copy/"
(cd "$tmp/copy" && ./gradlew --no-daemon build --console=plain > "$tmp/c1.txt" 2>&1)
sed -i.bak 's/"Hello, "/"Hi, "/' "$tmp/copy/src/main/java/demo/Hello.java"
rm "$tmp/copy/src/main/java/demo/Hello.java.bak"
if (cd "$tmp/copy" && ./gradlew --no-daemon build --console=plain > "$tmp/c2.txt" 2>&1); then
  echo "greet 를 바꿨는데 빌드가 성공했다" >&2
  cat "$tmp/c2.txt" >&2
  exit 1
fi
expect "$tmp/c2.txt" '> Task :compileJava$'
expect "$tmp/c2.txt" '> Task :compileTestJava UP-TO-DATE'
expect "$tmp/c2.txt" '> Task :test FAILED'

echo "3편 검사 통과"
