#!/bin/bash
# 지점별 금액 합계를 낸다(고친 버전, DEBUG=1 이면 추적을 trace.log 에 남긴다)
set -euo pipefail

sum_file() {
  local f=$1 branch amount
  count=0
  total=0
  while IFS=, read -r branch amount || [ -n "$branch" ]; do
    if [ "$branch" = branch ]; then
      continue
    fi
    count=$((count + 1))
    total=$((total + amount))
  done < "$f"
}

if [ "${DEBUG:-0}" = 1 ]; then
  exec 7>>trace.log
  BASH_XTRACEFD=7
  PS4='+ ${BASH_SOURCE##*/}:${LINENO}:${FUNCNAME[0]:-main}: '
  set -x
fi
sum_file "${1:?사용법: sum-fixed.sh 입력파일}"
set +x
echo "건수=$count 합계=$total"
