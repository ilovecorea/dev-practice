#!/bin/bash
# JDK 8 기준 폴더: Gradle과 Maven으로 각각 빌드하고 테스트한다. 테스트에 브로커나 Docker는 필요 없다.
# build 워크플로가 이 폴더에만 설치하는 JDK 8(JAVA_HOME_8_X64)을 쓴다.
set -euo pipefail
: "${JAVA_HOME_8_X64:?JDK 8이 설치되지 않았습니다}"
export JAVA_HOME="$JAVA_HOME_8_X64"
./gradlew --no-daemon build
./mvnw -B verify
