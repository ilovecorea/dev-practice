#!/bin/bash
# java8 폴더: 빌드 도구 없이 JDK 8의 javac 로 모든 예제를 컴파일하고, 스스로 끝나는 예제를 실행한다.
# build 워크플로가 이 폴더에만 설치하는 JDK 8(JAVA_HOME_8_X64)을 쓴다. ch02/java25 는 setup-java 가 설치한 JDK 25로 컴파일한다.
set -euo pipefail
: "${JAVA_HOME_8_X64:?JDK 8이 설치되지 않았습니다}"
J25="${JAVA_HOME_25_X64:-${JAVA_HOME:-}}" ./check.sh
