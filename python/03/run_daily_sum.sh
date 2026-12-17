#!/bin/bash
# 일별 합계 배치: 파이썬 스크립트를 실행하고 종료 코드를 그대로 돌려준다
cd /home/ops/work/03 || exit 1
out_file=$(/usr/bin/python3 daily_sum.py data --out out "$@")
rc=$?
if [ "$rc" -ne 0 ]; then
  echo "daily_sum.py 실패 (종료 코드 $rc)" >&2
  exit "$rc"
fi
echo "결과 파일: $out_file"
wc -l < "$out_file"
