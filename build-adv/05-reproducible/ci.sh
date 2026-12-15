#!/bin/bash
# 5편 재현 가능한 빌드와 의존성 잠금 실습을 검사한다.
#   - repro-app: Maven 과 Gradle 로 두 번 빌드해 JAR 체크섬이 같은지, 체크섬을 바꾸는 요인이 실제로 바꾸는지
#   - maven-artifact-plugin: check-buildplan 결과와, 파일 저장소에 배포한 JAR 와 다시 빌드한 JAR 비교
#   - rate-util, lock-app: 새 버전 배포 뒤 버전 범위와 1.+ 의 변화, Gradle 의존성 잠금, 동적 버전 금지
# Nexus 대신 임시 폴더의 파일 저장소를 쓰고, 소스를 고치는 실습은 임시 폴더에 복사한 사본에서 한다.
set -euo pipefail
cd "$(dirname "$0")"

WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
cp -R repro-app rate-util lock-app "$WORK"/
mkdir -p "$WORK/build"
REPO="file://$WORK/build/repo"   # rate-util 을 배포하는 파일 저장소(lock-app 이 ../build/repo 로 찾는다)
REF="file://$WORK/ref-repo"      # repro-app 을 배포해 compare 골의 비교 기준으로 쓰는 파일 저장소
M2="$WORK/m2"                    # 사용자의 ~/.m2/repository 를 건드리지 않는 로컬 저장소
G="--no-daemon -q"

sha() { if command -v sha256sum >/dev/null; then sha256sum "$1" | cut -d' ' -f1; else shasum -a 256 "$1" | cut -d' ' -f1; fi; }
same() { [ "$1" = "$2" ] || { echo "실패: 체크섬이 같아야 하는데 다르다 ($3)"; exit 1; }; echo "확인: $3 - 같음"; }
diff_() { [ "$1" != "$2" ] || { echo "실패: 체크섬이 달라야 하는데 같다 ($3)"; exit 1; }; echo "확인: $3 - 다름"; }
# 출력(표준 입력)에 기대 문구가 있는지 확인한다. 없으면 검사를 멈춘다.
has() { grep -F -- "$1" >/dev/null || { echo "실패: 기대 문구 없음: $1"; exit 1; }; echo "확인: $1"; }
# 명령이 실패하고 출력에 기대 문구가 있는지 확인한다.
expect_fail() {
  local pattern=$1; shift
  local out
  if out=$("$@" 2>&1); then echo "실패: 실패해야 하는데 성공했다: $*"; echo "$out" | tail -20; exit 1; fi
  echo "$out" | grep -F -- "$pattern" >/dev/null || { echo "실패: 기대 문구 없음: $pattern"; echo "$out" | tail -30; exit 1; }
  echo "확인(실패가 정상): $pattern"
}
# 명령이 성공하고 출력에 기대 문구가 있는지 확인한다.
expect_ok() {
  local pattern=$1; shift
  local out
  out=$("$@" 2>&1) || { echo "실패: $*"; echo "$out" | tail -30; exit 1; }
  echo "$out" | grep -F -- "$pattern" >/dev/null || { echo "실패: 기대 문구 없음: $pattern"; echo "$out" | tail -30; exit 1; }
  echo "확인: $pattern"
}

echo "== 1. Maven 재현 가능한 빌드"
cd "$WORK/repro-app"
MJAR=target/repro-app-1.0.0.jar
./mvnw -B -q -Dmaven.repo.local="$M2" clean package; a=$(sha $MJAR)
sleep 2
./mvnw -B -q -Dmaven.repo.local="$M2" clean package; b=$(sha $MJAR)
same "$a" "$b" "Maven 두 번 빌드"
# JAR 안의 파일 시각이 기본 POM 의 1980-02-01 로 고정되었는지 본다.
unzip -Z "$MJAR" | grep -F 'META-INF/MANIFEST.MF' | has '80-Feb-01 00:00'
# Maven 3.10.2 는 원본 파일의 권한을 JAR 에 그대로 기록한다.
chmod 600 src/main/resources/app.properties
./mvnw -B -q -Dmaven.repo.local="$M2" clean package; c=$(sha $MJAR)
diff_ "$a" "$c" "Maven 원본 파일 권한 600"
unzip -Z "$MJAR" | grep -F 'app.properties' | has '-rw-------'
chmod 644 src/main/resources/app.properties

echo "== 2. Gradle 재현 가능한 빌드"
GJAR=build/libs/repro-app-1.0.0.jar
./gradlew $G clean jar; a=$(sha $GJAR)
./gradlew $G clean jar; b=$(sha $GJAR)
same "$a" "$b" "Gradle 두 번 빌드"
# Gradle 9 는 권한도 0644 로 고정하므로 원본 권한을 바꿔도 같은 JAR 가 나온다.
chmod 600 src/main/resources/app.properties
./gradlew $G clean jar; c=$(sha $GJAR)
same "$a" "$c" "Gradle 원본 파일 권한 600"
chmod 644 src/main/resources/app.properties
# preserveFileTimestamps = true 로 되돌리면 빌드 시각이 기록되어 체크섬이 달라진다.
cp build.gradle build.gradle.orig
printf '\ntasks.withType(AbstractArchiveTask).configureEach {\n    preserveFileTimestamps = true\n}\n' >> build.gradle
./gradlew $G clean jar; d=$(sha $GJAR)
sleep 3
./gradlew $G clean jar; e=$(sha $GJAR)
diff_ "$d" "$e" "Gradle preserveFileTimestamps = true"
cp build.gradle.orig build.gradle

echo "== 3. 빌드 시각을 넣는 리소스"
cp pom.xml pom.xml.orig
perl -0pi -e 's#</project>#  <build>\n    <resources>\n      <resource>\n        <directory>src/main/resources</directory>\n        <filtering>true</filtering>\n      </resource>\n    </resources>\n  </build>\n</project>#' pom.xml
printf 'built=${maven.build.timestamp}\n' >> src/main/resources/app.properties
./mvnw -B -q -Dmaven.repo.local="$M2" clean package; a=$(sha $MJAR)
sleep 2
./mvnw -B -q -Dmaven.repo.local="$M2" clean package; b=$(sha $MJAR)
diff_ "$a" "$b" '${maven.build.timestamp} 필터링'
perl -pi -e 's/maven\.build\.timestamp/project.build.outputTimestamp/' src/main/resources/app.properties
./mvnw -B -q -Dmaven.repo.local="$M2" clean package; a=$(sha $MJAR)
sleep 2
./mvnw -B -q -Dmaven.repo.local="$M2" clean package; b=$(sha $MJAR)
same "$a" "$b" '${project.build.outputTimestamp} 필터링'
unzip -p "$MJAR" app.properties | has 'built=1980-02-01T00:00:00Z'
cp pom.xml.orig pom.xml
printf 'greeting=hello\n' > src/main/resources/app.properties

echo "== 4. maven-artifact-plugin"
AP=org.apache.maven.plugins:maven-artifact-plugin:3.7.0
expect_ok "No known issue in 6 plugins" ./mvnw -B -Dmaven.repo.local="$M2" $AP:check-buildplan
# maven-jar-plugin 3.1.0 을 지정하면 [ERROR] 가 나오지만 종료 코드는 0 이다(글과 같은 결과).
perl -0pi -e 's#</project>#  <build>\n    <plugins>\n      <plugin>\n        <groupId>org.apache.maven.plugins</groupId>\n        <artifactId>maven-jar-plugin</artifactId>\n        <version>3.1.0</version>\n      </plugin>\n    </plugins>\n  </build>\n</project>#' pom.xml
expect_ok "plugin with non-reproducible output: org.apache.maven.plugins:maven-jar-plugin:3.1.0, require minimum 3.2.0" \
  ./mvnw -B -Dmaven.repo.local="$M2" $AP:check-buildplan
cp pom.xml.orig pom.xml
# Nexus 대신 파일 저장소에 배포하고, 로컬 저장소를 새로 지정해 다시 빌드한 결과와 비교한다.
./mvnw -B -q -Dmaven.repo.local="$M2" clean deploy -DaltDeploymentRepository=filerepo::"$REF"
expect_ok "rebuild comparison result: 2 files match" \
  ./mvnw -B -Dmaven.repo.local="$WORK/m2-compare" clean verify $AP:compare -Dreference.repo=ref::"$REF"
has 'ko=0' < target/repro-app-1.0.0.buildcompare
# 권한이 다른 PC 에서 빌드한 상황을 흉내 내면 JAR 가 달라 빌드가 실패한다.
chmod 600 src/main/resources/app.properties
expect_fail "rebuild comparison result: 1 files match, 1 differ" \
  ./mvnw -B -Dmaven.repo.local="$WORK/m2-compare" clean verify $AP:compare -Dreference.repo=ref::"$REF"
chmod 644 src/main/resources/app.properties

echo "== 5. 새 버전 배포 뒤의 버전 범위와 1.+"
cd "$WORK/rate-util"
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-lib" deploy -DaltDeploymentRepository=filerepo::"$REPO"
cd "$WORK/lock-app"
DT=org.apache.maven.plugins:maven-dependency-plugin:3.11.0:tree
expect_ok "rate-util:jar:1.0.0:compile" ./mvnw -B -Dmaven.repo.local="$M2" $DT
./gradlew $G dependencies --write-locks >/dev/null
has 'com.example.lock:rate-util:1.0.0=compileClasspath,runtimeClasspath,testCompileClasspath,testRuntimeClasspath' < gradle.lockfile
# rate-util 1.1.0 배포. 라이브러리는 앱과 다른 로컬 저장소로 빌드해, 앱의 로컬 저장소에 1.1.0 이 설치되지 않게 한다.
cd "$WORK/rate-util"
perl -pi -e 's#<version>1\.0\.0</version>#<version>1.1.0</version>#' pom.xml
./mvnw -B -q -Dmaven.repo.local="$WORK/m2-lib" clean deploy -DaltDeploymentRepository=filerepo::"$REPO"
cd "$WORK/lock-app"
# -U 없이는 로컬 저장소의 메타데이터(updatePolicy daily)로 1.0.0, -U 를 붙이면 1.1.0
expect_ok "rate-util:jar:1.0.0:compile" ./mvnw -B -Dmaven.repo.local="$M2" $DT
expect_ok "rate-util:jar:1.1.0:compile" ./mvnw -U -B -Dmaven.repo.local="$M2" $DT

echo "== 6. Gradle 의존성 잠금"
expect_ok "rate-util 1.0.0" ./gradlew $G run --refresh-dependencies
./gradlew $G dependencies --update-locks com.example.lock:rate-util --refresh-dependencies >/dev/null
has 'com.example.lock:rate-util:1.1.0=' < gradle.lockfile
expect_ok "rate-util 1.1.0" ./gradlew $G run
# --write-locks 는 전체를 다시 해석하므로 1.0.0 으로 되돌린 잠금 파일도 1.1.0 이 된다.
perl -pi -e 's/rate-util:1\.1\.0=/rate-util:1.0.0=/' gradle.lockfile
./gradlew $G dependencies --write-locks >/dev/null
has 'com.example.lock:rate-util:1.1.0=' < gradle.lockfile

echo "== 7. 잠금 파일과 해석 결과의 불일치"
cp build.gradle build.gradle.orig
perl -pi -e "s#(implementation 'com.example.lock:rate-util:1\\.\\+')#\$1\n    implementation 'org.apache.commons:commons-text:1.15.0'#" build.gradle
expect_fail "Resolved 'org.apache.commons:commons-text:1.15.0' which is not part of the dependency lock state" ./gradlew $G compileJava
expect_fail "Resolved 'org.apache.commons:commons-lang3:3.20.0' which is not part of the dependency lock state" ./gradlew $G compileJava
./gradlew $G dependencies --write-locks >/dev/null
./gradlew $G compileJava; echo "확인: --write-locks 뒤 빌드 성공"
cp build.gradle.orig build.gradle
./gradlew $G dependencies --write-locks >/dev/null
# 잠금 파일 1.0.0, 선언 1.1.0
perl -pi -e 's/rate-util:1\.1\.0=/rate-util:1.0.0=/' gradle.lockfile
perl -pi -e "s#rate-util:1\\.\\+#rate-util:1.1.0#" build.gradle
expect_fail "'com.example.lock:rate-util:{strictly 1.0.0}' because of the following reason: Dependency version enforced by Dependency Locking" ./gradlew $G compileJava
# 잠금 파일 1.1.0, 선언 1.0.0 이면 성공하고 1.1.0 을 쓴다.
perl -pi -e 's/rate-util:1\.0\.0=/rate-util:1.1.0=/' gradle.lockfile
perl -pi -e "s#rate-util:1\\.1\\.0'#rate-util:1.0.0'#" build.gradle
expect_ok "rate-util 1.1.0" ./gradlew $G run
cp build.gradle.orig build.gradle

echo "== 8. 동적 버전 금지"
expect_fail "Dependency com.example.lock:rate-util:jar:1.1.0 (compile) is referenced with a banned dynamic version [1.0,2.0)" \
  ./mvnw -B -Dmaven.repo.local="$M2" -Pban-dynamic validate
expect_fail "Could not resolve com.example.lock:rate-util:1.+: Resolution strategy disallows usage of dynamic versions" \
  ./gradlew $G compileJava -PbanDynamic

echo "5편 검사 통과"
