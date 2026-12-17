#!/bin/bash
# set -e 가 멈추지 않는 곳을 고친 버전
set -euo pipefail
shopt -s inherit_errexit

die() {
  echo "$(date '+%F %T') [ERROR] $*" >&2
  exit 1
}

check_dir() {
  ls -d "$1" || return
  echo "check_dir: ls 다음 줄 실행"
}

count_err() {
  local n
  n=$(grep -c ERROR "$1") || [ $? -eq 1 ] || die "로그를 읽지 못했습니다: $1"
  echo "count_err: n=[$n]"
}

if check_dir /data/in; then echo "check_dir 성공"; else echo "check_dir 실패"; fi
count_err "${1:?사용법: errexit-fixed.sh 로그파일}"
echo "끝까지 실행"
