#!/bin/bash
# 시리즈 폴더 하나를 빌드하고 테스트한다. 폴더 안에서 실행한다.
#   .github/ci/build.sh <폴더>
# .github/ci/<폴더>.sh 가 있으면 그 파일을 실행하고, 없으면 빌드 도구를 찾아 기본 명령을 실행한다.
set -euo pipefail
folder="$1"
here="$(cd "$(dirname "$0")" && pwd)"

if [ -f "$here/$folder.sh" ]; then
  exec bash "$here/$folder.sh"
fi

# Gradle 과 Maven 설정이 함께 있으면 둘 다 실행해, 두 설정이 모두 동작하는지 확인한다.
ran=0
if [ -x ./gradlew ]; then
  ./gradlew --no-daemon build
  ran=1
fi
if [ -x ./mvnw ]; then
  ./mvnw -B verify
  ran=1
elif [ -f pom.xml ]; then
  mvn -B verify
  ran=1
fi
if [ "$ran" = 0 ]; then
  echo "빌드 파일이 없습니다. .github/ci/$folder.sh 를 만들어 명령을 적습니다." >&2
  exit 1
fi
