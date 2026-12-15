#!/bin/bash
# legacy 폴더: 레거시 프로젝트(루트)는 JDK 8로, 전환 단계 폴더 네 개는 JDK 25로 빌드한다.
# 실습 DB(Oracle)가 필요한 실행과 회귀 검증은 글의 명령으로 로컬에서 실행한다.
# build 워크플로가 이 폴더에만 설치하는 JDK 8(JAVA_HOME_8_X64)을 쓴다.
set -euo pipefail
: "${JAVA_HOME_8_X64:?JDK 8이 설치되지 않았습니다}"
J25="${JAVA_HOME_25_X64:-$JAVA_HOME}"

JAVA_HOME="$JAVA_HOME_8_X64" ./mvnw -B package
for m in java25 boot framework mybatis; do
  JAVA_HOME="$J25" ./mvnw -B -f "$m/pom.xml" package
done

# 도구: 셸 스크립트 문법을 확인하고, Java 파일을 컴파일한다.
for f in tools/*.sh; do bash -n "$f"; done
out="$(mktemp -d)"
for f in tools/*.java; do
  echo "javac: $f"
  "$J25/bin/javac" -cp mybatis/target/classes -d "$out" "$f"
done
