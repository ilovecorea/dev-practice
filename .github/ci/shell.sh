#!/bin/bash
# shell 폴더: 실습 이미지를 빌드하고, 그 안의 bash 로 모든 스크립트의 문법을 검사한다.
# 06/space.sh 는 here document 의 끝 표시를 공백으로 들여써 일부러 문법 오류를 내는 예제라 뺀다.
set -euo pipefail

docker build -q -t ci-shell-lab:1 .
docker run --rm -v "$PWD:/src:ro" -w /src ci-shell-lab:1 bash -c '
  set -e
  for f in $(find . -name "*.sh" ! -path "./06/space.sh" | sort); do
    bash -n "$f"
  done
  echo "문법 검사 통과: $(find . -name "*.sh" ! -path "./06/space.sh" | wc -l)개"
'
