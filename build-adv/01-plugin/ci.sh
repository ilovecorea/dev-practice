#!/bin/bash
# 심화편 1편(플러그인) 실습 검사.
# 이 폴더에서 bash ci.sh 로 실행한다. JDK 25 와 인터넷 연결이 필요하다.
#
# - Maven 로컬 저장소는 ~/.m2 대신 build/ci-m2 를 쓴다. 직접 만든 buildinfo-maven-plugin 도 여기에 설치한다.
# - 글에서 POM 이나 build.gradle 을 고쳐 가며 확인한 예(단계 생략, pluginManagement, 없는 버전, 이전 플러그인 ID)는
#   임시 폴더에 복사한 뒤 고쳐서 실행한다. 원본 파일은 바꾸지 않는다.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD
M2="$ROOT/build/ci-m2"
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT

# Maven 은 Wrapper 로, 배치 모드(-B)와 내려받기 진행 표시 없이(-ntp) 실행한다.
mvnw() { ./mvnw -B -ntp -Dmaven.repo.local="$M2" "$@"; }
gradlew() { ./gradlew --no-daemon --console=plain "$@"; }

# 출력에 기대한 문구가 있는지 확인한다. 없으면 출력 끝부분을 보여 주고 실패한다.
expect() {
  local out="$1" pattern="$2"
  if ! grep -qE -- "$pattern" <<<"$out"; then
    echo "기대한 문구가 없다: $pattern"
    tail -40 <<<"$out"
    exit 1
  fi
}
# 명령이 실패해야 하는 예. 성공하면 검사가 실패하고, 실패하면 출력을 돌려준다.
must_fail() {
  local out
  if out=$("$@" 2>&1); then
    echo "실패해야 하는 명령이 성공했다: $*"
    exit 1
  fi
  printf '%s' "$out"
}
# perl 로 파일을 고친다. GNU sed 와 BSD sed 의 -i 옵션 차이를 피하려는 것이다.
edit() { perl -0pi -e "$1" "$2"; }

echo "--- Maven: buildinfo-maven-plugin 설치"
cd "$ROOT/buildinfo-maven-plugin"
out=$(mvnw clean install)
expect "$out" 'java-annotations mojo extractor found 1 mojo descriptor'
expect "$(unzip -p target/buildinfo-maven-plugin-1.0.jar META-INF/maven/plugin.xml)" '<goalPrefix>buildinfo</goalPrefix>'

echo "--- Maven: hello 빌드(copy-dependencies 와 buildinfo:write)"
cd "$ROOT/hello"
out=$(mvnw clean package)
expect "$out" 'buildinfo:1.0:write \(default\) @ hello'
expect "$out" 'dependency:3.11.0:copy-dependencies \(copy-libs\) @ hello'
test -f target/lib/commons-text-1.14.0.jar
test -f target/lib/commons-lang3-3.18.0.jar
expect "$(cat target/classes/build-info.properties)" '^team=deposit$'
expect "$(java -cp 'target/hello-1.0.jar:target/lib/*' app.Main)" '^Hello Build Plugin$'

echo "--- Maven: 명령에서 골 실행(default-cli 와 @copy-libs)"
out=$(mvnw dependency:copy-dependencies)
expect "$out" 'copy-dependencies \(default-cli\)'
test -d target/dependency
rm -rf target/lib
out=$(mvnw dependency:copy-dependencies@copy-libs)
expect "$out" 'copy-dependencies \(copy-libs\)'
test -f target/lib/commons-text-1.14.0.jar

echo "--- Maven: POM 의 configuration 이 -D 값보다 먼저 적용됨"
mvnw -q buildinfo:write -Dbuildinfo.team=x
expect "$(cat target/classes/build-info.properties)" '^team=deposit$'

echo "--- Maven: help:describe 와 versions 플러그인"
out=$(mvnw help:describe -Dplugin=dependency -Dgoal=copy-dependencies -Ddetail)
expect "$out" 'Bound to phase: process-sources'
out=$(mvnw org.codehaus.mojo:versions-maven-plugin:2.21.0:display-dependency-updates)
expect "$out" 'org.apache.commons:commons-text \.+ 1\.14\.0 ->'

echo "--- Maven: phase 를 지우면 기본 단계(process-sources)에서 실행됨"
cp -R "$ROOT/hello" "$WORK/nophase"
cd "$WORK/nophase"
rm -rf target
edit 's{<phase>package</phase>}{}' pom.xml
out=$(mvnw clean compile)
# copy-dependencies 줄이 compile 줄보다 먼저 나와야 한다.
copy_line=$(grep -nE 'copy-dependencies \(copy-libs\)' <<<"$out" | head -1 | cut -d: -f1)
compile_line=$(grep -nE 'compiler:3\.16\.0:compile ' <<<"$out" | head -1 | cut -d: -f1)
if [ -z "$copy_line" ] || [ -z "$compile_line" ] || [ "$copy_line" -gt "$compile_line" ]; then
  echo "copy-dependencies 가 컴파일보다 먼저 실행되지 않았다"; tail -40 <<<"$out"; exit 1
fi

echo "--- Maven: pluginManagement 에만 적은 플러그인은 빌드에서 실행되지 않음"
cp -R "$ROOT/hello" "$WORK/pm"
cd "$WORK/pm"
rm -rf target
# maven-dependency-plugin 블록을 <plugins> 에서 빼서 <pluginManagement> 에 넣고, versions-maven-plugin 2.21.0 도 추가한다.
edit 's{(\n\s*<plugin>\s*<groupId>org\.apache\.maven\.plugins</groupId>\s*<artifactId>maven-dependency-plugin</artifactId>.*?</plugin>)}{}s and $b=$1; s{(\n\s*</plugins>\s*</pluginManagement>)}{$b\n        <plugin><groupId>org.codehaus.mojo</groupId><artifactId>versions-maven-plugin</artifactId><version>2.21.0</version></plugin>$1}s' pom.xml
out=$(mvnw clean versions:display-dependency-updates package)
expect "$out" 'versions:2\.21\.0:display-dependency-updates \(default-cli\)'
if grep -q 'copy-dependencies' <<<"$out" || [ -d target/lib ]; then
  echo "pluginManagement 에만 적은 copy-dependencies 가 실행되었다"; exit 1
fi

echo "--- Maven: 없는 플러그인 버전(3.99.0)은 실패하는 것이 정상"
cp -R "$ROOT/hello" "$WORK/badmvn"
cd "$WORK/badmvn"
rm -rf target
# 앞선 실행이 남긴 '찾지 못함' 기록이 있으면 오류 문구가 달라지므로 지운다.
rm -rf "$M2/org/apache/maven/plugins/maven-dependency-plugin/3.99.0"
edit 's{<version>3\.11\.0</version>}{<version>3.99.0</version>}' pom.xml
out=$(must_fail mvnw package)
expect "$out" 'Could not find artifact org.apache.maven.plugins:maven-dependency-plugin:jar:3.99.0'

echo "--- Gradle: hello 빌드(copyLibs 와 writeBuildInfo)"
cd "$ROOT/hello"
out=$(gradlew clean build)
expect "$out" '> Task :buildSrc:pluginDescriptors'
expect "$out" '> Task :copyLibs'
expect "$out" '> Task :writeBuildInfo$'
test -f build/lib/commons-text-1.14.0.jar
test -f build/lib/commons-lang3-3.18.0.jar
expect "$(cat build/resources/main/build-info.properties)" '^team=deposit$'
expect "$(java -cp 'build/libs/hello-1.0.jar:build/lib/*' app.Main)" '^Hello Build Plugin$'

echo "--- Gradle: 입력이 그대로면 UP-TO-DATE"
out=$(gradlew build)
expect "$out" '> Task :writeBuildInfo UP-TO-DATE'
out=$(gradlew help --task writeBuildInfo)
expect "$out" "registered by plugin 'demo.buildinfo'"
out=$(gradlew dependencyUpdates)
expect "$out" 'org.apache.commons:commons-text \[1\.14\.0 ->'
out=$(gradlew buildEnvironment)
expect "$out" 'io.github.ben-manes:gradle-versions-plugin:0.67.0'

echo "--- Gradle: team 을 바꾸면 writeBuildInfo 를 다시 실행"
mkdir -p "$WORK/loan"
cp -R build.gradle settings.gradle src buildSrc gradlew gradle "$WORK/loan/"
cd "$WORK/loan"
edit "s{team = 'deposit'}{team = 'loan'}" build.gradle
out=$(gradlew build)
expect "$out" '> Task :writeBuildInfo$'
expect "$(cat build/resources/main/build-info.properties)" '^team=loan$'

echo "--- Gradle: 없는 플러그인 버전(0.99.0)은 실패하는 것이 정상"
edit "s{version '0\.67\.0'}{version '0.99.0'}" build.gradle
out=$(must_fail gradlew help)
expect "$out" "Plugin \[id: 'io.github.ben-manes.versions', version: '0.99.0'\] was not found"
expect "$out" 'Gradle Central Plugin Repository'

echo "--- Gradle: 이전 플러그인(0.53.0)과 이전 ID 의 경고"
edit "s{id 'io\.github\.ben-manes\.versions' version '0\.99\.0'}{id 'com.github.ben-manes.versions' version '0.53.0'}" build.gradle
out=$(gradlew dependencyUpdates --warning-mode all)
expect "$out" 'Invocation of Task.project at execution time has been deprecated. This will fail with an error in Gradle 10'
edit "s{version '0\.53\.0'}{version '0.67.0'}" build.gradle
out=$(gradlew dependencyUpdates --warning-mode all)
expect "$out" 'The com.github.ben-manes.versions plugin id is deprecated; apply io.github.ben-manes.versions instead.'
if grep -q 'Invocation of Task.project' <<<"$out"; then
  echo "0.67.0 에서도 Task.project 경고가 나왔다"; exit 1
fi

echo "01-plugin 검사 통과"
