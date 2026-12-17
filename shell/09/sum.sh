#!/bin/bash
# 지점별 금액 합계를 낸다(디버깅 실습용, 버그가 있다)
set -euo pipefail

sum_file() {
  local f=$1 branch amount
  count=0
  total=0
  while IFS=, read -r branch amount; do
    if [ "$branch" = branch ]; then
      continue
    fi
    count=$((count + 1))
    total=$((total + amount))
  done < "$f"
}

sum_file "${1:?사용법: sum.sh 입력파일}"
echo "건수=$count 합계=$total"
