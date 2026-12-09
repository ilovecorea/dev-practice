#!/bin/bash
# 시리즈 폴더 하나를 빌드하고 테스트한다. 폴더 안에서 실행한다.
#   .github/ci/build.sh <폴더>
# .github/ci/<폴더>.sh 가 있으면 그 파일을 실행하고, 없으면 빌드 도구를 찾아 기본 명령을 실행한다.
set -euo pipefail
folder="$1"
here="$(cd "$(dirname "$0")" && pwd)"

if [ -f "$here/$folder.sh" ]; then
  exec bash "$here/$folder.sh"
elif [ -x ./gradlew ]; then
  exec ./gradlew --no-daemon build
elif [ -x ./mvnw ]; then
  exec ./mvnw -B verify
elif [ -f pom.xml ]; then
  exec mvn -B verify
else
  echo "빌드 파일이 없습니다. .github/ci/$folder.sh 를 만들어 명령을 적습니다." >&2
  exit 1
fi
