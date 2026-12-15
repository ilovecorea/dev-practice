#!/bin/bash
# 편별 폴더(NN-주제/)의 ci.sh 를 번호 순서대로 모두 실행한다.
#   bash ci.sh          모든 편
#   bash ci.sh 03 05    고른 편만(폴더 이름의 앞 번호)
# 편마다 Maven 과 Gradle 빌드를 함께 실행하고, 일부러 실패시키는 예는 실패하는지 확인한다.
set -euo pipefail
cd "$(dirname "$0")"
java -version 2>&1 | head -1

if [ "$#" -gt 0 ]; then
  dirs=()
  for n in "$@"; do dirs+=("$n"-*/); done
else
  dirs=([0-9][0-9]-*/)
fi

for d in "${dirs[@]}"; do
  d="${d%/}"
  echo "=== $d"
  start=$SECONDS
  (cd "$d" && bash ci.sh)
  echo "=== $d 통과 ($((SECONDS - start))초)"
done
