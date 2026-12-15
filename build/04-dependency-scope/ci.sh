#!/bin/bash
# 4편(의존성 범위와 구성) 실습 검사.
# 프로젝트마다 Maven 래퍼와 Gradle 래퍼로 빌드하고, 범위와 구성에 따라 의존성이 들어간 곳이 글과 같은지 확인한다.
# 일부러 실패하는 예(runtime 범위 클래스를 소스에서 쓰기, 런처 빼기, compileOnly, Lombok 프로세서 빼기 등)는
# 임시 폴더에 복사한 프로젝트에서 실행해, 실패하는지와 오류 문구를 확인한다.
# m-lib 와 g-multi 의 lib 는 홈 폴더가 아닌 임시 로컬 저장소에 설치한다.
set -euo pipefail
cd "$(dirname "$0")"
root=$(pwd)

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# 임시 로컬 저장소. 설치한 결과물은 $tmp/m2 에 쓰고, 이미 내려받은 라이브러리는 ~/.m2/repository 에서 읽기만 한다.
m2="$tmp/m2"
mvnrepo=(-Dmaven.repo.local="$m2" -Dmaven.repo.local.tail="$HOME/.m2/repository")

# 출력에 기대한 줄이 있는지 확인한다. 없으면 출력 전체를 보여 주고 실패한다.
expect() {
  local out=$1 pattern=$2
  if ! grep -qE -- "$pattern" "$out"; then
    echo "기대한 출력이 없다: $pattern" >&2
    cat "$out" >&2
    exit 1
  fi
}
reject() {
  local out=$1 pattern=$2
  if grep -qE -- "$pattern" "$out"; then
    echo "나오면 안 되는 출력이 있다: $pattern" >&2
    cat "$out" >&2
    exit 1
  fi
}
# 명령이 실패해야 하는 경우에 쓴다. 성공하면 검사를 실패로 끝낸다.
must_fail() {
  local out=$1; shift
  if "$@" > "$out" 2>&1; then
    echo "실패해야 하는 명령이 성공했다: $*" >&2
    cat "$out" >&2
    exit 1
  fi
}
# 프로젝트 폴더를 빌드 결과물 없이 임시 폴더로 복사하고, 복사한 경로를 출력한다.
copy_project() {
  local src=$1 name=$2
  mkdir -p "$tmp/$name"
  (cd "$root/$src" && tar --exclude=./target --exclude=./build --exclude=./.gradle -cf - .) | (cd "$tmp/$name" && tar -xf -)
  echo "$tmp/$name"
}
# 파일에서 패턴에 맞는 줄을 지운다(GNU sed, BSD sed 모두 동작).
delete_lines() {
  local pattern=$1 file=$2
  sed -i.bak "/$pattern/d" "$file" && rm "$file.bak"
}

echo "--- m-app: 범위별 의존성 트리와 WAR 파일"
(cd m-app && ./mvnw -B -ntp clean package dependency:tree) > "$tmp/mapp.txt"
expect "$tmp/mapp.txt" 'jakarta.servlet:jakarta.servlet-api:jar:6.1.0:provided'
expect "$tmp/mapp.txt" 'com.h2database:h2:jar:2.5.252:runtime'
expect "$tmp/mapp.txt" 'org.junit.platform:junit-platform-engine:jar:6.1.3:test'
expect "$tmp/mapp.txt" 'Tests run: 2, Failures: 0'
unzip -Z1 m-app/target/m-app-1.0.war | grep '^WEB-INF/lib/.' | sort > "$tmp/mwar.txt"
printf 'WEB-INF/lib/commons-lang3-3.22.0.jar\nWEB-INF/lib/h2-2.5.252.jar\n' | diff - "$tmp/mwar.txt"

echo "--- m-app: runtime 범위 클래스를 소스에서 쓰면 컴파일 오류(실패가 정상)"
d=$(copy_project m-app m-dbcheck)
cp errors/DbCheck.java "$d/src/main/java/demo/"
must_fail "$tmp/dbcheck.txt" bash -c "cd '$d' && ./mvnw -B -ntp compile"
expect "$tmp/dbcheck.txt" 'DbCheck.java:\[5,22\] package org.h2 does not exist'

echo "--- m-app: 테스트 코드에서는 runtime 범위 클래스를 써도 컴파일된다"
d=$(copy_project m-app m-h2test)
cp errors/H2DriverTest.java "$d/src/test/java/demo/"
(cd "$d" && ./mvnw -B -ntp test) > "$tmp/mh2.txt"
expect "$tmp/mh2.txt" 'Tests run: 3, Failures: 0, Errors: 0'

echo "--- g-app: 구성별 클래스패스와 WAR 파일"
(cd g-app && ./gradlew --no-daemon -q printClasspaths) > "$tmp/gcp.txt"
expect "$tmp/gcp.txt" '^compileClasspath: commons-lang3-3.22.0.jar jakarta.servlet-api-6.1.0.jar$'
# runtimeOnly(H2)는 테스트 컴파일 클래스패스에 없고, 테스트 실행 클래스패스에만 있다.
grep '^testCompileClasspath:' "$tmp/gcp.txt" > "$tmp/gtcc.txt"
reject "$tmp/gtcc.txt" 'h2-'
reject "$tmp/gtcc.txt" 'junit-jupiter-engine'
expect "$tmp/gcp.txt" '^testRuntimeClasspath: .*h2-2.5.252.jar.*junit-jupiter-engine-6.1.3.jar.*junit-platform-launcher-6.1.3.jar'
(cd g-app && ./gradlew --no-daemon clean build --console=plain) > "$tmp/gapp.txt" 2>&1
unzip -Z1 g-app/build/libs/g-app-1.0.war | grep '^WEB-INF/lib/.' | sort > "$tmp/gwar.txt"
diff "$tmp/mwar.txt" "$tmp/gwar.txt"

echo "--- g-app: 테스트 코드에서 runtimeOnly 클래스를 쓰면 compileTestJava 실패(실패가 정상)"
d=$(copy_project g-app g-h2test)
cp errors/H2DriverTest.java "$d/src/test/java/demo/"
must_fail "$tmp/gh2.txt" bash -c "cd '$d' && ./gradlew --no-daemon test --console=plain"
expect "$tmp/gh2.txt" '> Task :compileTestJava FAILED'
expect "$tmp/gh2.txt" 'package org.h2 does not exist'

echo "--- g-app: JUnit Platform 런처를 빼면 test 실패(실패가 정상)"
d=$(copy_project g-app g-nolauncher)
delete_lines "junit-platform-launcher'" "$d/build.gradle"
must_fail "$tmp/gnl.txt" bash -c "cd '$d' && ./gradlew --no-daemon test --console=plain"
expect "$tmp/gnl.txt" 'Failed to load JUnit Platform'

echo "--- g-app: 서블릿 API를 java 플러그인의 compileOnly 로 선언하면 테스트 실행 중 실패(실패가 정상)"
d=$(copy_project g-app g-compileonly)
sed -i.bak -e "s/id 'war'/id 'java'/" -e "s/^    providedCompile /    compileOnly /" "$d/build.gradle" && rm "$d/build.gradle.bak"
(cd "$d" && ./gradlew --no-daemon -q printClasspaths) > "$tmp/gco-cp.txt"
test "$(grep -c servlet "$tmp/gco-cp.txt")" = 1
expect "$tmp/gco-cp.txt" '^compileClasspath: .*jakarta.servlet-api'
must_fail "$tmp/gco.txt" bash -c "cd '$d' && ./gradlew --no-daemon test --console=plain"
expect "$tmp/gco.txt" '> Task :compileTestJava$'
expect "$tmp/gco.txt" 'createsServlet\(\) FAILED'
cat "$d"/build/test-results/test/*.xml > "$tmp/gco-xml.txt"
expect "$tmp/gco-xml.txt" 'java.lang.NoClassDefFoundError: jakarta/servlet/http/HttpServlet'
expect "$tmp/gco-xml.txt" 'Caused by: java.lang.ClassNotFoundException: jakarta.servlet.http.HttpServlet'

echo "--- m-lib, m-consumer: Maven의 전이 의존성 범위"
(cd m-lib && ./mvnw -B -ntp "${mvnrepo[@]}" clean install) > "$tmp/mlib.txt"
test -f "$m2/demo/m-lib/1.0/m-lib-1.0.jar"
(cd m-consumer && ./mvnw -B -ntp "${mvnrepo[@]}" dependency:tree) > "$tmp/mcons-tree.txt"
expect "$tmp/mcons-tree.txt" '\\- demo:m-lib:jar:1.0:compile'
expect "$tmp/mcons-tree.txt" '\+- org.apache.commons:commons-lang3:jar:3.22.0:compile'
expect "$tmp/mcons-tree.txt" '\\- com.h2database:h2:jar:2.5.252:runtime'
reject "$tmp/mcons-tree.txt" 'servlet|junit'
(cd m-consumer && ./mvnw -B -ntp "${mvnrepo[@]}" clean compile dependency:analyze) > "$tmp/mcons-an.txt"
expect "$tmp/mcons-an.txt" 'Used undeclared dependencies found:'
expect "$tmp/mcons-an.txt" 'org.apache.commons:commons-lang3:jar:3.22.0:compile'

echo "--- g-multi: api 와 implementation"
(cd g-multi && ./gradlew --no-daemon -q :app:run) > "$tmp/run.txt"
expect "$tmp/run.txt" '^HELLO, GRADLE$'
(cd g-multi && ./gradlew --no-daemon -q :lib:generatePomFileForMavenJavaPublication)
pom=g-multi/lib/build/publications/mavenJava/pom-default.xml
# 의존성마다 artifactId 와 scope 를 한 줄로 모아 비교한다.
awk '/<artifactId>/{gsub(/.*<artifactId>|<\/artifactId>.*/,""); a=$0} /<scope>/{gsub(/.*<scope>|<\/scope>.*/,""); print a, $0}' "$pom" > "$tmp/scopes.txt"
printf 'slf4j-api compile\ncommons-lang3 runtime\nh2 runtime\n' | diff - "$tmp/scopes.txt"
reject "$pom" 'servlet'

echo "--- g-multi: app 에서 commons-lang3 선언을 빼면 컴파일 오류(실패가 정상)"
d=$(copy_project g-multi g-multi-nolang)
delete_lines "^    implementation 'org.apache.commons:commons-lang3" "$d/app/build.gradle"
must_fail "$tmp/gml.txt" bash -c "cd '$d' && ./gradlew --no-daemon :app:compileJava --console=plain"
expect "$tmp/gml.txt" 'package org.apache.commons.lang3 does not exist'
(cd "$d" && ./gradlew --no-daemon -q :app:dependencies --configuration compileClasspath) > "$tmp/gml-cp.txt"
reject "$tmp/gml-cp.txt" 'commons-lang3'
expect "$tmp/gml-cp.txt" 'org.slf4j:slf4j-api:2.0.20'
(cd "$d" && ./gradlew --no-daemon -q :app:dependencies --configuration runtimeClasspath) > "$tmp/gml-rcp.txt"
expect "$tmp/gml-rcp.txt" 'org.apache.commons:commons-lang3:3.22.0'
expect "$tmp/gml-rcp.txt" 'com.h2database:h2:2.5.252'

echo "--- Gradle이 발행한 lib 를 Maven 프로젝트에서 쓰면 commons-lang3는 runtime 범위(컴파일 실패가 정상)"
(cd g-multi && ./gradlew --no-daemon -q :lib:publishToMavenLocal -Dmaven.repo.local="$m2")
test -f "$m2/demo/lib/1.0/lib-1.0.pom"
d=$(copy_project m-consumer m-consumer-glib)
sed -i.bak 's/<artifactId>m-lib<\/artifactId>/<artifactId>lib<\/artifactId>/' "$d/pom.xml" && rm "$d/pom.xml.bak"
sed -i.bak 's/LibGreeter/Greeter/' "$d/src/main/java/demo/Consumer.java" && rm "$d/src/main/java/demo/Consumer.java.bak"
(cd "$d" && ./mvnw -B -ntp "${mvnrepo[@]}" dependency:tree) > "$tmp/mcg-tree.txt"
expect "$tmp/mcg-tree.txt" 'org.apache.commons:commons-lang3:jar:3.22.0:runtime'
must_fail "$tmp/mcg.txt" bash -c "cd '$d' && ./mvnw -B -ntp -Dmaven.repo.local='$m2' -Dmaven.repo.local.tail='$HOME/.m2/repository' compile"
expect "$tmp/mcg.txt" 'package org.apache.commons.lang3 does not exist'

echo "--- g-consumer: Maven으로 만든 m-lib 를 Gradle에서 쓰기"
(cd g-consumer && ./gradlew --no-daemon -q printClasspaths -Dmaven.repo.local="$m2") > "$tmp/gcons.txt"
expect "$tmp/gcons.txt" '^compileClasspath: commons-lang3-3.22.0.jar m-lib-1.0.jar$'
expect "$tmp/gcons.txt" '^runtimeClasspath: commons-lang3-3.22.0.jar h2-2.5.252.jar m-lib-1.0.jar$'
(cd g-consumer && ./gradlew --no-daemon -q clean compileJava -Dmaven.repo.local="$m2")

echo "--- m-lombok: annotationProcessorPaths"
(cd m-lombok && ./mvnw -B -ntp clean compile) > "$tmp/mlombok.txt" 2>&1
test "$(java -cp m-lombok/target/classes demo.LombokMain)" = Kim
d=$(copy_project m-lombok m-lombok-noproc)
python3 - "$d/pom.xml" <<'PY'
import re, sys
p = sys.argv[1]
s = open(p, encoding='utf-8').read()
s = re.sub(r'<configuration>.*?</configuration>', '', s, flags=re.S)
open(p, 'w', encoding='utf-8').write(s)
PY
must_fail "$tmp/mln.txt" bash -c "cd '$d' && ./mvnw -B -ntp compile"
expect "$tmp/mln.txt" 'cannot find symbol'
d=$(copy_project m-lombok m-lombok-nodep)
python3 - "$d/pom.xml" <<'PY'
import re, sys
p = sys.argv[1]
s = open(p, encoding='utf-8').read()
s = re.sub(r'<dependencies>.*?</dependencies>', '', s, flags=re.S)
open(p, 'w', encoding='utf-8').write(s)
PY
must_fail "$tmp/mld.txt" bash -c "cd '$d' && ./mvnw -B -ntp compile"
expect "$tmp/mld.txt" 'package lombok does not exist'

echo "--- g-lombok: annotationProcessor"
(cd g-lombok && ./gradlew --no-daemon -q clean compileJava) > "$tmp/glombok.txt" 2>&1
test "$(java -cp g-lombok/build/classes/java/main demo.LombokMain)" = Kim
d=$(copy_project g-lombok g-lombok-noproc)
delete_lines "^    annotationProcessor " "$d/build.gradle"
must_fail "$tmp/gln.txt" bash -c "cd '$d' && ./gradlew --no-daemon compileJava --console=plain"
expect "$tmp/gln.txt" 'cannot find symbol'

echo "4편 검사 통과"
