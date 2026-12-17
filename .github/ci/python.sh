#!/bin/bash
# python 폴더: 실습 이미지를 빌드하고, 그 안의 Python 3.9로 모든 .py 파일의 문법과 10편 테스트를 확인한다.
# 01/match.py 는 3.10 문법이라 3.9에서 일부러 문법 오류를 내는 예제라 뺀다.
set -euo pipefail

docker build -q -t ci-python-lab:1 .
docker run --rm -e PYTHONDONTWRITEBYTECODE=1 -v "$PWD:/src:ro" -w /src ci-python-lab:1 bash -c '
  set -e
  n=0
  for f in $(find . -name "*.py" ! -path "./01/match.py" | sort); do
    python3 -c "import ast,sys; ast.parse(open(sys.argv[1], encoding=\"utf-8\").read(), sys.argv[1])" "$f"
    n=$((n+1))
  done
  echo "문법 검사 통과: ${n}개"
  cd 10 && PYTHONPATH=app python3 -m unittest discover -s tests
'
