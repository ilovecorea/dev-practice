#!/bin/bash
# legacy 폴더: 레거시 프로젝트(루트)는 JDK 8로, 전환 단계 폴더 네 개는 JDK 25로 빌드한다.
# Maven과 Gradle로 각각 빌드하고, 두 도구의 결과물에 같은 클래스와 라이브러리가 들어 있는지 비교한다.
# 실습 DB(Oracle)가 필요한 실행과 회귀 검증은 글의 명령으로 로컬에서 실행한다.
# build 워크플로가 이 폴더에만 설치하는 JDK 8(JAVA_HOME_8_X64)을 쓴다.
set -euo pipefail
: "${JAVA_HOME_8_X64:?JDK 8이 설치되지 않았습니다}"
J25="${JAVA_HOME_25_X64:-$JAVA_HOME}"

JAVA_HOME="$JAVA_HOME_8_X64" ./mvnw -B package
for m in java25 boot framework mybatis; do
  JAVA_HOME="$J25" ./mvnw -B -f "$m/pom.xml" package
done

# Gradle은 gradle.properties 의 설정으로 JAVA_HOME_8_X64, JAVA_HOME_25_X64 의 JDK를 찾는다
JAVA_HOME="$J25" ./gradlew --no-daemon build

same() {
  diff <(unzip -Z1 "$1" | grep -E "$3" | sort) <(unzip -Z1 "$2" | grep -E "$3" | sort)
  echo "같음: $1, $2"
}
same target/legacy-deposit.war build/libs/legacy-deposit.war 'WEB-INF/(lib|classes)/'
same java25/target/legacy-deposit.war java25/build/libs/legacy-deposit.war 'WEB-INF/(lib|classes)/'
for m in boot framework mybatis; do
  same "$m/target/legacy-deposit.jar" "$m/build/libs/legacy-deposit.jar" 'BOOT-INF/(lib|classes)/'
done

# 도구: 셸 스크립트 문법을 확인하고, Java 파일을 컴파일한다.
for f in tools/*.sh; do bash -n "$f"; done
out="$(mktemp -d)"
for f in tools/*.java; do
  echo "javac: $f"
  "$J25/bin/javac" -cp mybatis/target/classes -d "$out" "$f"
done
