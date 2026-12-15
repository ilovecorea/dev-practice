#!/bin/bash
# 심화편 2편(공통 빌드 설정) 실습 검사.
# 이 폴더에서 bash ci.sh 로 실행한다. JDK 25 와 인터넷 연결이 필요하다.
#
# - 폴더 전체를 임시 폴더에 복사해 실행한다. Gradle 이 배포하는 ../repo 와, 글에서 고쳐 가며 확인한 예가
#   원본 폴더에 남지 않게 하려는 것이다.
# - Maven 로컬 저장소는 ~/.m2 대신 build/ci-m2 를 쓴다. 부모 POM(corp-parent)을 여기에 설치한 뒤 업무 프로젝트를 빌드한다.
# - JDK 21 이 있으면(GitHub Actions 의 JAVA_HOME_21_X64 또는 macOS 의 java_home) enforcer 규칙 위반과
#   Gradle 툴체인 변경도 확인한다. 없으면 그 단계만 건너뛴다.
# - 표준프레임워크 Boot Parent 예(corp-egov-parent, deposit-web)는 Maven Central 에 없는 표준프레임워크 저장소가
#   필요하므로 검사하지 않는다. 실행 방법은 README.md 에 있다.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD
M2="$ROOT/build/ci-m2"
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT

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
# 클래스 파일의 major version 을 출력한다(69 는 Java 25, 65 는 Java 21).
major() { javap -v -cp build/classes/java/main app.Greeting | sed -n 's/.*major version: //p'; }

# JDK 21 위치를 찾는다. 없으면 빈 값이다.
J21="${JAVA_HOME_21_X64:-}"
if [ -z "$J21" ] && [ -x /usr/libexec/java_home ]; then
  J21=$(/usr/libexec/java_home -v 21 2>/dev/null || true)
fi

for d in corp-parent deposit-app corp-conventions corp-catalog; do
  cp -R "$ROOT/$d" "$WORK/$d"
  rm -rf "$WORK/$d/target" "$WORK/$d/build" "$WORK/$d/.gradle"
done
rm -rf "$M2/com/example"

echo "--- Maven: 부모 POM 설치"
cd "$WORK/corp-parent"
out=$(mvnw install)
expect "$out" 'enforcer:3\.7\.0:enforce \(enforce-build-env\) @ corp-parent'
expect "$out" 'corp-parent/1\.0\.0/corp-parent-1\.0\.0\.pom'

echo "--- Maven: 부모 POM 을 상속한 업무 프로젝트 빌드"
cd "$WORK/deposit-app"
out=$(mvnw clean package)
expect "$out" 'enforcer:3\.7\.0:enforce \(enforce-build-env\) @ deposit-app'
expect "$out" 'surefire:3\.6\.1:test'
expect "$out" 'Tests run: 1, Failures: 0, Errors: 0, Skipped: 0'
[ "$(mvnw -q help:evaluate -Dexpression=maven.compiler.release -DforceStdout)" = 25 ]
[ "$(mvnw -q help:evaluate -Dexpression=maven.compiler.release -DforceStdout -Djava.version=21)" = 21 ]

if [ -n "$J21" ]; then
  echo "--- Maven: JDK 21 로 빌드하면 enforcer 규칙에서 실패하는 것이 정상"
  out=$(JAVA_HOME="$J21" must_fail mvnw package)
  expect "$out" 'RequireJavaVersion failed with message'
  expect "$out" 'which is not in the allowed range \[25,\)'
  out=$(JAVA_HOME="$J21" must_fail mvnw -Denforcer.skip clean package)
  expect "$out" 'Skipping Rule Enforcement\.'
  expect "$out" 'release version 25 not supported'
else
  echo "--- JDK 21 이 없어 enforcer 규칙 위반 확인을 건너뛴다"
fi

echo "--- Maven: 자식 POM 의 <rules> 속성에 따라 실행되는 enforcer 규칙(표 1)"
# 속성, 기대하는 규칙 순서를 차례로 넘긴다.
check_rules() {
  local name="$1" attr="$2" want="$3" dir="$WORK/rules-$1"
  cp -R "$WORK/deposit-app" "$dir"
  cd "$dir"
  rm -rf target
  edit 's#</dependencies>\n</project>#</dependencies>
  <build>
    <plugins>
      <plugin>
        <artifactId>maven-enforcer-plugin</artifactId>
        <executions>
          <execution>
            <id>enforce-build-env</id>
            <configuration>
              <rules'"$attr"'>
                <bannedDependencies>
                  <excludes><exclude>commons-logging:commons-logging</exclude></excludes>
                </bannedDependencies>
              </rules>
            </configuration>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build>
</project>#' pom.xml
  local got
  got=$(mvnw validate | sed -n 's/.*Rule [0-9]*: org\.apache\.maven\.enforcer\.rules\.[a-z]*\.\([A-Za-z]*\) passed.*/\1/p' | tr '\n' ' ')
  if [ "$got" != "$want" ]; then
    echo "$name: 기대한 규칙 순서는 [$want], 실제는 [$got]"
    exit 1
  fi
}
check_rules merge "" "BannedDependencies RequireMavenVersion RequireJavaVersion "
check_rules append ' combine.children="append"' "RequireMavenVersion RequireJavaVersion BannedDependencies "
check_rules override ' combine.self="override"' "BannedDependencies "
cd "$WORK/deposit-app"
out=$(mvnw validate -Denforcer.skip)
expect "$out" 'Skipping Rule Enforcement\.'

echo "--- Maven: 부모 POM 1.1.0 설치와 versions:update-parent"
cp -R "$WORK/corp-parent" "$WORK/corp-parent-1.1.0"
cd "$WORK/corp-parent-1.1.0"
edit 's#<version>1\.0\.0</version>#<version>1.1.0</version>#' pom.xml
mvnw -q install
cp -R "$WORK/deposit-app" "$WORK/deposit-app-update"
cd "$WORK/deposit-app-update"
out=$(mvnw org.codehaus.mojo:versions-maven-plugin:2.21.0:display-parent-updates)
expect "$out" 'com\.example\.build:corp-parent \.+ 1\.0\.0 -> 1\.1\.0'
mvnw -q org.codehaus.mojo:versions-maven-plugin:2.21.0:update-parent
expect "$(sed -n '/<parent>/,/<\/parent>/p' pom.xml)" '<version>1\.1\.0</version>'
test -f pom.xml.versionsBackup

echo "--- Gradle: convention plugin 과 버전 카탈로그 배포"
cd "$WORK/corp-conventions"
out=$(gradlew publish)
expect "$out" 'publishCorp\.java-conventionsPluginMarkerMavenPublicationToCorpRepository'
expect "$out" 'publishPluginMavenPublicationToCorpRepository'
out=$(gradlew help --task pluginDescriptors)
expect "$out" 'JavaGradlePluginPlugin'
cd "$WORK/corp-catalog"
gradlew -q publish
test -f "$WORK/repo/com/example/build/corp-conventions/1.0.0/corp-conventions-1.0.0.jar"
test -f "$WORK/repo/corp/java-conventions/corp.java-conventions.gradle.plugin/1.0.0/corp.java-conventions.gradle.plugin-1.0.0.pom"
expect "$(cat "$WORK/repo/com/example/build/corp-catalog/1.0.0/corp-catalog-1.0.0.toml")" \
  'commons-text = \{group = "org.apache.commons", name = "commons-text", version = "1.15.0" \}'

echo "--- Gradle: 업무 프로젝트에 적용"
cd "$WORK/deposit-app"
out=$(gradlew clean build)
expect "$out" '> Task :test'
expect "$out" 'BUILD SUCCESSFUL'
[ "$(major)" = 69 ]
out=$(gradlew buildEnvironment)
expect "$out" 'corp\.java-conventions:corp\.java-conventions\.gradle\.plugin:1\.0\.0'
expect "$out" 'com\.example\.build:corp-conventions:1\.0\.0'

if [ -n "$J21" ]; then
  echo "--- Gradle: 업무 프로젝트가 툴체인을 Java 21 로 바꿈"
  cp -R "$WORK/deposit-app" "$WORK/deposit-app-21"
  cd "$WORK/deposit-app-21"
  printf '\njava {\n    toolchain {\n        languageVersion = JavaLanguageVersion.of(21)\n    }\n}\n' >> build.gradle
  gradlew -q clean build -Porg.gradle.java.installations.paths="$J21" -Porg.gradle.java.installations.auto-download=false
  [ "$(major)" = 65 ]
else
  echo "--- JDK 21 이 없어 Gradle 툴체인 변경 확인을 건너뛴다"
fi

echo "--- Gradle: 기본 모드에서는 플러그인이 추가한 저장소만 찾아 실패하는 것이 정상"
cp -R "$WORK/deposit-app" "$WORK/deposit-app-prefer"
cd "$WORK/deposit-app-prefer"
edit "s#implementation corp\.commons\.text#implementation corp.commons.text\n    implementation 'com.example.build:corp-conventions:1.0.0'#" build.gradle
out=$(must_fail gradlew build)
expect "$out" 'Could not find com\.example\.build:corp-conventions:1\.0\.0\.'
expect "$out" 'https://repo\.maven\.apache\.org/maven2/com/example/build/corp-conventions/1\.0\.0/corp-conventions-1\.0\.0\.pom'

echo "--- Gradle: FAIL_ON_PROJECT_REPOS 와 convention plugin 1.0.0 은 실패하는 것이 정상"
cp -R "$WORK/deposit-app" "$WORK/deposit-app-fail"
cd "$WORK/deposit-app-fail"
edit 's#dependencyResolutionManagement \{\n#dependencyResolutionManagement {\n    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS\n#' settings.gradle
out=$(must_fail gradlew help)
expect "$out" "repository 'MavenRepo' was added by plugin 'corp\.java-conventions'"

echo "--- Gradle: repositories 를 지운 convention plugin 1.1.0 으로 올리면 성공"
cp -R "$WORK/corp-conventions" "$WORK/corp-conventions-1.1.0"
cd "$WORK/corp-conventions-1.1.0"
rm -rf build .gradle
edit "s#version = '1\.0\.0'#version = '1.1.0'#" build.gradle
edit 's#repositories \{\n    mavenCentral\(\)\n\}\n##' src/main/groovy/corp.java-conventions.gradle
if grep -q mavenCentral src/main/groovy/corp.java-conventions.gradle; then
  echo "convention plugin 에서 repositories 블록을 지우지 못했다"; exit 1
fi
gradlew -q publish
cd "$WORK/deposit-app-fail"
edit "s#id 'corp\.java-conventions' version '1\.0\.0'#id 'corp.java-conventions' version '1.1.0'#" build.gradle
out=$(gradlew clean build)
expect "$out" 'BUILD SUCCESSFUL'

echo "--- Gradle: includeBuild 로 수정 중인 convention plugin 적용"
cp -R "$WORK/deposit-app" "$WORK/deposit-app-include"
cd "$WORK/deposit-app-include"
edit "s#pluginManagement \{\n#pluginManagement {\n    includeBuild('../corp-conventions')\n#" settings.gradle
edit "s#id 'corp\.java-conventions' version '1\.0\.0'#id 'corp.java-conventions'#" build.gradle
out=$(gradlew clean build)
expect "$out" '> Task :corp-conventions:compileGroovyPlugins'
expect "$out" '> Task :corp-conventions:jar'
expect "$out" 'BUILD SUCCESSFUL'

echo "02-convention 검사 통과"
